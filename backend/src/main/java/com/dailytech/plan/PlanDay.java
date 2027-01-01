package com.dailytech.plan;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "plan_day")
public class PlanDay {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "study_plan_id", nullable = false)
    private StudyPlan studyPlan;

    @Column(name = "local_date", nullable = false)
    private LocalDate localDate;

    @Column(name = "sequence_number", nullable = false)
    private int sequenceNumber;

    @Column(name = "available_minutes", nullable = false)
    private int availableMinutes;

    @Column(name = "estimated_minutes", nullable = false)
    private int estimatedMinutes;

    @Column(name = "fits_available_time", nullable = false)
    private boolean fitsAvailableTime;

    @OneToMany(mappedBy = "planDay", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @OrderBy("sequenceNumber ASC")
    private List<PlanDayActivity> activities = new ArrayList<>();

    protected PlanDay() {
    }

    public PlanDay(LocalDate localDate, int sequenceNumber, int availableMinutes, int estimatedMinutes,
                   boolean fitsAvailableTime) {
        this.localDate = localDate;
        this.sequenceNumber = sequenceNumber;
        this.availableMinutes = availableMinutes;
        this.estimatedMinutes = estimatedMinutes;
        this.fitsAvailableTime = fitsAvailableTime;
    }

    void setStudyPlan(StudyPlan studyPlan) { this.studyPlan = studyPlan; }

    public void addActivity(PlanDayActivity activity) {
        activities.add(activity);
        activity.setPlanDay(this);
    }

    public LocalDate getLocalDate() { return localDate; }
    public int getSequenceNumber() { return sequenceNumber; }
    public int getAvailableMinutes() { return availableMinutes; }
    public int getEstimatedMinutes() { return estimatedMinutes; }
    public boolean isFitsAvailableTime() { return fitsAvailableTime; }
    public List<PlanDayActivity> getActivities() { return activities; }
}
