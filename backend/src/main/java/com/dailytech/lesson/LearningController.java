package com.dailytech.lesson;

import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/learning")
public class LearningController {
    private final LearningService learning;

    public LearningController(LearningService learning) {
        this.learning = learning;
    }

    @GetMapping
    public LearningResponse getProgress(Authentication authentication) {
        return learning.getProgress(authentication.getName());
    }

    @PostMapping("/{curriculumItemId}/complete")
    public LearningResponse completeLesson(Authentication authentication, @PathVariable Long curriculumItemId) {
        return learning.completeLesson(authentication.getName(), curriculumItemId);
    }
}
