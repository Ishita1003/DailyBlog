package com.dailytech.plan;

import com.dailytech.track.Track;
import com.dailytech.track.TrackRepository;
import com.dailytech.user.AppUser;
import com.dailytech.user.AppUserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.time.DateTimeException;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;

@Service
public class StudyPlanService {
    private final AppUserRepository users;
    private final TrackRepository tracks;
    private final CurriculumItemRepository curriculumItems;
    private final StudyPlanRepository studyPlans;

    public StudyPlanService(AppUserRepository users, TrackRepository tracks,
                            CurriculumItemRepository curriculumItems, StudyPlanRepository studyPlans) {
        this.users = users;
        this.tracks = tracks;
        this.curriculumItems = curriculumItems;
        this.studyPlans = studyPlans;
    }

    @Transactional(readOnly = true)
    public StudyPlanResponse getCurrent(String email) {
        AppUser user = findUser(email);
        StudyPlan plan = studyPlans.findByUserId(user.getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "You have not created a study plan yet."));
        Track track = tracks.findById(plan.getTrackId()).orElseThrow();
        int totalActivities = curriculumItems.findAllByTrackIdOrderBySequenceNumberAsc(track.getId()).size();
        return toResponse(plan, track, totalActivities);
    }

    @Transactional(readOnly = true)
    public StudyPlanResponse preview(String email, SaveStudyPlanRequest request) {
        AppUser user = findUser(email);
        Track track = findTrack(request.trackSlug());
        StudyPlan draft = buildPlan(user.getId(), track, request);
        int totalActivities = curriculumItems.findAllByTrackIdOrderBySequenceNumberAsc(track.getId()).size();
        return toResponse(draft, track, totalActivities);
    }

    @Transactional
    public StudyPlanResponse createOrReplace(String email, SaveStudyPlanRequest request) {
        AppUser user = findUser(email);
        Track track = findTrack(request.trackSlug());
        StudyPlan plan = buildPlan(user.getId(), track, request);
        int totalActivities = curriculumItems.findAllByTrackIdOrderBySequenceNumberAsc(track.getId()).size();
        studyPlans.deleteByUserId(user.getId());
        studyPlans.flush();
        StudyPlan saved = studyPlans.save(plan);
        return toResponse(saved, track, totalActivities);
    }

    private Track findTrack(String slug) {
        return tracks.findBySlugAndActiveTrue(slug)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.BAD_REQUEST, "Choose an available learning track."));
    }

    private StudyPlan buildPlan(Long userId, Track track, SaveStudyPlanRequest request) {
        ZoneId zoneId;
        try {
            zoneId = ZoneId.of(request.timeZone());
        } catch (DateTimeException exception) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "Choose a valid time zone, such as America/Los_Angeles.");
        }
        if (request.startDate().isBefore(LocalDate.now(zoneId))) {
            throw new ResponseStatusException(HttpStatus.BAD_REQUEST, "The plan start date must be today or later in your time zone.");
        }

        List<CurriculumItem> curriculum = curriculumItems.findAllByTrackIdOrderBySequenceNumberAsc(track.getId());
        if (curriculum.isEmpty()) {
            throw new ResponseStatusException(HttpStatus.CONFLICT, "This track does not have a curriculum yet.");
        }

        LocalDate endDate = request.startDate().plusMonths(request.durationMonths());
        int availableDays = Math.toIntExact(ChronoUnit.DAYS.between(request.startDate(), endDate));
        StudyPlan plan = new StudyPlan(userId, track.getId(), request.startDate(),
                request.durationMonths(), request.dailyStudyMinutes(), zoneId.getId());

        int curriculumIndex = 0;
        for (int dayIndex = 0; dayIndex < availableDays && curriculumIndex < curriculum.size(); dayIndex++) {
            LocalDate date = request.startDate().plusDays(dayIndex);
            List<PlanDayActivity> activities = new ArrayList<>();
            int totalMinutes = 0;
            int activitySequence = 1;

            while (curriculumIndex < curriculum.size()) {
                CurriculumItem item = curriculum.get(curriculumIndex);
                boolean isFirstActivity = activitySequence == 1;
                if (!isFirstActivity && totalMinutes + item.getEstimatedMinutes() > request.dailyStudyMinutes()) {
                    break;
                }
                activities.add(new PlanDayActivity(item.getId(), item.getTitle(), item.getEstimatedMinutes(), activitySequence++));
                totalMinutes += item.getEstimatedMinutes();
                curriculumIndex++;
                if (totalMinutes >= request.dailyStudyMinutes()) {
                    break;
                }
            }

            boolean fits = totalMinutes <= request.dailyStudyMinutes();
            PlanDay planDay = new PlanDay(date, dayIndex + 1, request.dailyStudyMinutes(), totalMinutes, fits);
            activities.forEach(planDay::addActivity);
            plan.addDay(planDay);
        }
        return plan;
    }

    private AppUser findUser(String email) {
        return users.findByEmail(email).orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED));
    }

    private StudyPlanResponse toResponse(StudyPlan plan, Track track, int totalActivities) {
        return toResponse(plan, track, totalActivities,
                plan.getDays().stream().anyMatch(day -> !day.isFitsAvailableTime()));
    }

    private StudyPlanResponse toResponse(StudyPlan plan, Track track, int totalActivities, boolean hasFitWarnings) {
        List<StudyPlanResponse.Day> days = plan.getDays().stream()
                .map(day -> new StudyPlanResponse.Day(
                        day.getLocalDate(), day.getSequenceNumber(), day.getAvailableMinutes(),
                        day.getEstimatedMinutes(), day.isFitsAvailableTime(),
                        day.getActivities().stream()
                                .map(activity -> new StudyPlanResponse.Activity(activity.getCurriculumItemId(),
                                        activity.getTitle(), activity.getEstimatedMinutes(), activity.getSequenceNumber()))
                                .toList()
                )).toList();
        int scheduledActivities = days.stream().mapToInt(day -> day.activities().size()).sum();
        boolean scheduleComplete = scheduledActivities == totalActivities;
        List<String> warnings = new ArrayList<>();
        if (hasFitWarnings) {
            warnings.add("Some activities individually take longer than your daily study time. Increase your daily minutes to fit them.");
        }
        if (!scheduleComplete) {
            warnings.add((totalActivities - scheduledActivities) + " curriculum activities do not fit within this duration. Choose a longer duration or more daily study time.");
        }
        return new StudyPlanResponse(plan.getId(), track.getSlug(), track.getName(), plan.getStartDate(),
                plan.getStartDate().plusMonths(plan.getDurationMonths()).minusDays(1), plan.getDurationMonths(),
                plan.getDailyStudyMinutes(), plan.getTimeZone(), totalActivities, scheduledActivities,
                scheduleComplete, hasFitWarnings || !scheduleComplete, List.copyOf(warnings),
                plan.getCreatedAt(), days);
    }
}
