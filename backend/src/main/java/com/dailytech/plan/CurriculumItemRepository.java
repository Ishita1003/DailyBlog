package com.dailytech.plan;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CurriculumItemRepository extends JpaRepository<CurriculumItem, Long> {
    List<CurriculumItem> findAllByTrackIdOrderBySequenceNumberAsc(Long trackId);
}
