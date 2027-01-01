package com.dailytech.plan;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

public record StudyPlanResponse(
        Long id,
        String trackSlug,
        String trackName,
        LocalDate startDate,
        LocalDate endDate,
        int durationMonths,
        int dailyStudyMinutes,
        String timeZone,
        int totalActivities,
        int scheduledActivities,
        boolean scheduleComplete,
        boolean hasFitWarnings,
        List<String> warnings,
        Instant createdAt,
        List<Day> days
) {
    public record Day(
            LocalDate date,
            int dayNumber,
            int availableMinutes,
            int estimatedMinutes,
            boolean fitsAvailableTime,
            List<Activity> activities
    ) {
    }

    public record Activity(Long curriculumItemId, String title, int estimatedMinutes, int sequenceNumber) {
    }
}
