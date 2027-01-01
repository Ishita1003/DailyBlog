package com.dailytech.lesson;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Collection;
import java.util.List;
import java.util.Optional;

public interface LessonProgressRepository extends JpaRepository<LessonProgress, Long> {
    Optional<LessonProgress> findByUserIdAndCurriculumItemId(Long userId, Long curriculumItemId);
    List<LessonProgress> findAllByUserIdAndCurriculumItemIdIn(Long userId, Collection<Long> curriculumItemIds);
}
