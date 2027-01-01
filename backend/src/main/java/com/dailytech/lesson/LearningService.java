package com.dailytech.lesson;

import com.dailytech.plan.CurriculumItem;
import com.dailytech.plan.CurriculumItemRepository;
import com.dailytech.plan.PlanDayActivity;
import com.dailytech.plan.StudyPlan;
import com.dailytech.plan.StudyPlanRepository;
import com.dailytech.user.AppUser;
import com.dailytech.user.AppUserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Service
public class LearningService {
    private final AppUserRepository users;
    private final StudyPlanRepository studyPlans;
    private final CurriculumItemRepository curriculumItems;
    private final LessonRepository lessons;
    private final LessonProgressRepository progress;

    public LearningService(AppUserRepository users, StudyPlanRepository studyPlans,
                           CurriculumItemRepository curriculumItems, LessonRepository lessons,
                           LessonProgressRepository progress) {
        this.users = users;
        this.studyPlans = studyPlans;
        this.curriculumItems = curriculumItems;
        this.lessons = lessons;
        this.progress = progress;
    }

    @Transactional(readOnly = true)
    public LearningResponse getProgress(String email) {
        AppUser user = findUser(email);
        StudyPlan plan = findPlan(user.getId());
        List<CurriculumItem> planned = plannedItems(plan);
        Map<Long, LessonProgress> completed = completedFor(user.getId(), planned);
        LearningResponse.LessonDetail next = planned.stream()
                .filter(item -> !completed.containsKey(item.getId()))
                .map(item -> toLesson(item, lessons.findById(item.getId()).orElse(null), null))
                .filter(java.util.Objects::nonNull)
                .findFirst().orElse(null);
        return new LearningResponse(completed.size(), planned.size(), next);
    }

    @Transactional
    public LearningResponse completeLesson(String email, Long curriculumItemId) {
        AppUser user = findUser(email);
        StudyPlan plan = findPlan(user.getId());
        List<CurriculumItem> planned = plannedItems(plan);
        CurriculumItem item = planned.stream().filter(candidate -> candidate.getId().equals(curriculumItemId))
                .findFirst().orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "That activity is not in your saved study plan."));
        Lesson lesson = lessons.findById(item.getId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Lesson content is not available yet."));
        progress.findByUserIdAndCurriculumItemId(user.getId(), item.getId())
                .orElseGet(() -> progress.save(new LessonProgress(user.getId(), item.getId())));

        Map<Long, LessonProgress> completed = completedFor(user.getId(), planned);
        LearningResponse.LessonDetail next = planned.stream()
                .filter(candidate -> !completed.containsKey(candidate.getId()))
                .map(candidate -> toLesson(candidate, lessons.findById(candidate.getId()).orElse(null), null))
                .filter(java.util.Objects::nonNull)
                .findFirst().orElse(null);
        return new LearningResponse(completed.size(), planned.size(), next);
    }

    private AppUser findUser(String email) {
        return users.findByEmail(email).orElseThrow(() -> new ResponseStatusException(HttpStatus.UNAUTHORIZED));
    }

    private StudyPlan findPlan(Long userId) {
        return studyPlans.findByUserId(userId)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Create a study plan to unlock lessons."));
    }

    private List<CurriculumItem> plannedItems(StudyPlan plan) {
        List<Long> activityIds = plan.getDays().stream().flatMap(day -> day.getActivities().stream())
                .map(PlanDayActivity::getCurriculumItemId).filter(java.util.Objects::nonNull).distinct().toList();
        Map<Long, CurriculumItem> byId = curriculumItems.findAllById(activityIds).stream()
                .collect(Collectors.toMap(CurriculumItem::getId, Function.identity()));
        return activityIds.stream().map(byId::get).filter(java.util.Objects::nonNull)
                .sorted(java.util.Comparator.comparingInt(CurriculumItem::getSequenceNumber)).toList();
    }

    private Map<Long, LessonProgress> completedFor(Long userId, List<CurriculumItem> planned) {
        List<Long> ids = planned.stream().map(CurriculumItem::getId).toList();
        if (ids.isEmpty()) return Map.of();
        return progress.findAllByUserIdAndCurriculumItemIdIn(userId, ids).stream()
                .collect(Collectors.toMap(LessonProgress::getCurriculumItemId, Function.identity()));
    }

    private LearningResponse.LessonDetail toLesson(CurriculumItem item, Lesson lesson, LessonProgress completion) {
        if (lesson == null) return null;
        return new LearningResponse.LessonDetail(item.getId(), item.getSequenceNumber(), item.getTitle(), item.getSummary(),
                item.getEstimatedMinutes(), lesson.getIntroduction(), lesson.getContent(), lesson.getKeyTakeaway(),
                completion == null ? null : completion.getCompletedAt());
    }
}
