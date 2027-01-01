package com.dailytech.lesson;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.time.Instant;

@Entity
@Table(name = "lesson_progress")
public class LessonProgress {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(name = "curriculum_item_id", nullable = false)
    private Long curriculumItemId;

    @Column(name = "completed_at", nullable = false, insertable = false, updatable = false)
    private Instant completedAt;

    protected LessonProgress() { }

    public LessonProgress(Long userId, Long curriculumItemId) {
        this.userId = userId;
        this.curriculumItemId = curriculumItemId;
    }

    public Long getId() { return id; }
    public Long getUserId() { return userId; }
    public Long getCurriculumItemId() { return curriculumItemId; }
    public Instant getCompletedAt() { return completedAt; }
}
