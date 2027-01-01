package com.dailytech.plan;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OrderBy;
import jakarta.persistence.Table;

import java.time.Instant;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "study_plan")
public class StudyPlan {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false, unique = true)
    private Long userId;

    @Column(name = "track_id", nullable = false)
    private Long trackId;

    @Column(name = "start_date", nullable = false)
    private LocalDate startDate;

    @Column(name = "duration_months", nullable = false)
    private int durationMonths;

    @Column(name = "daily_study_minutes", nullable = false)
    private int dailyStudyMinutes;

    @Column(name = "time_zone", nullable = false, length = 64)
    private String timeZone;

    @Column(name = "created_at", insertable = false, updatable = false)
    private Instant createdAt;

    @OneToMany(mappedBy = "studyPlan", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
    @OrderBy("sequenceNumber ASC")
    private List<PlanDay> days = new ArrayList<>();

    protected StudyPlan() {
    }

    public StudyPlan(Long userId, Long trackId, LocalDate startDate, int durationMonths,
                     int dailyStudyMinutes, String timeZone) {
        this.userId = userId;
        this.trackId = trackId;
        this.startDate = startDate;
        this.durationMonths = durationMonths;
        this.dailyStudyMinutes = dailyStudyMinutes;
        this.timeZone = timeZone;
    }

    public void addDay(PlanDay day) {
        days.add(day);
        day.setStudyPlan(this);
    }

    public Long getId() { return id; }
    public Long getUserId() { return userId; }
    public Long getTrackId() { return trackId; }
    public LocalDate getStartDate() { return startDate; }
    public int getDurationMonths() { return durationMonths; }
    public int getDailyStudyMinutes() { return dailyStudyMinutes; }
    public String getTimeZone() { return timeZone; }
    public Instant getCreatedAt() { return createdAt; }
    public List<PlanDay> getDays() { return days; }
}
