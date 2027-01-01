package com.dailytech.plan;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface StudyPlanRepository extends JpaRepository<StudyPlan, Long> {
    Optional<StudyPlan> findByUserId(Long userId);
    void deleteByUserId(Long userId);
}
