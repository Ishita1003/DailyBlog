package com.dailytech.plan;

import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/study-plan")
public class StudyPlanController {
    private final StudyPlanService studyPlans;

    public StudyPlanController(StudyPlanService studyPlans) {
        this.studyPlans = studyPlans;
    }

    @GetMapping
    public StudyPlanResponse getCurrentPlan(Authentication authentication) {
        return studyPlans.getCurrent(authentication.getName());
    }

    @PostMapping("/preview")
    public StudyPlanResponse previewPlan(Authentication authentication,
                                         @Valid @RequestBody SaveStudyPlanRequest request) {
        return studyPlans.preview(authentication.getName(), request);
    }

    @PostMapping
    public StudyPlanResponse savePlan(Authentication authentication,
                                      @Valid @RequestBody SaveStudyPlanRequest request) {
        return studyPlans.createOrReplace(authentication.getName(), request);
    }
}
