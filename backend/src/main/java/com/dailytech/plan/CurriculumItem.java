package com.dailytech.plan;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "curriculum_item")
public class CurriculumItem {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "track_id", nullable = false)
    private Long trackId;

    @Column(name = "sequence_number", nullable = false)
    private int sequenceNumber;

    @Column(nullable = false, length = 160)
    private String title;

    @Column(nullable = false, length = 500)
    private String summary;

    @Column(name = "estimated_minutes", nullable = false)
    private int estimatedMinutes;

    @Enumerated(EnumType.STRING)
    @Column(name = "activity_type", nullable = false, length = 16)
    private ActivityType activityType;

    protected CurriculumItem() {
    }

    public Long getId() { return id; }
    public Long getTrackId() { return trackId; }
    public int getSequenceNumber() { return sequenceNumber; }
    public String getTitle() { return title; }
    public String getSummary() { return summary; }
    public int getEstimatedMinutes() { return estimatedMinutes; }
    public ActivityType getActivityType() { return activityType; }

    public enum ActivityType { STUDY, PRACTICE, REVIEW }
}
