package com.dailytech.plan;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

@Entity
@Table(name = "plan_day_activity")
public class PlanDayActivity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "plan_day_id", nullable = false)
    private PlanDay planDay;

    @Column(name = "curriculum_item_id")
    private Long curriculumItemId;

    @Column(nullable = false, length = 160)
    private String title;

    @Column(name = "estimated_minutes", nullable = false)
    private int estimatedMinutes;

    @Column(name = "sequence_number", nullable = false)
    private int sequenceNumber;

    protected PlanDayActivity() {
    }

    public PlanDayActivity(Long curriculumItemId, String title, int estimatedMinutes, int sequenceNumber) {
        this.curriculumItemId = curriculumItemId;
        this.title = title;
        this.estimatedMinutes = estimatedMinutes;
        this.sequenceNumber = sequenceNumber;
    }

    void setPlanDay(PlanDay planDay) { this.planDay = planDay; }

    public Long getCurriculumItemId() { return curriculumItemId; }
    public String getTitle() { return title; }
    public int getEstimatedMinutes() { return estimatedMinutes; }
    public int getSequenceNumber() { return sequenceNumber; }
}
