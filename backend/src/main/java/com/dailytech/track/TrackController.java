package com.dailytech.track;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/tracks")
public class TrackController {
    private final TrackRepository tracks;

    public TrackController(TrackRepository tracks) {
        this.tracks = tracks;
    }

    @GetMapping
    public List<TrackResponse> listTracks() {
        return tracks.findAllByActiveTrueOrderByNameAsc().stream()
                .map(track -> new TrackResponse(track.getSlug(), track.getName(), track.getDescription()))
                .toList();
    }

    public record TrackResponse(String slug, String name, String description) {
    }
}
