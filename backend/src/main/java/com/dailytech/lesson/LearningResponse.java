package com.dailytech.lesson;

import java.time.Instant;

public record LearningResponse(int completedLessons, int totalLessons, LessonDetail nextLesson) {
    public record LessonDetail(Long curriculumItemId, int sequenceNumber, String title, String summary,
                               int estimatedMinutes, String introduction, String content, String keyTakeaway,
                               Instant completedAt) { }
}
