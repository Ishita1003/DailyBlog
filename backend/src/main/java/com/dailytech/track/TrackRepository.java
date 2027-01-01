package com.dailytech.track;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface TrackRepository extends JpaRepository<Track, Long> {
    List<Track> findAllByActiveTrueOrderByNameAsc();
    Optional<Track> findBySlugAndActiveTrue(String slug);
}
