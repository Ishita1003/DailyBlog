package com.dailytech.plan;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public record SaveStudyPlanRequest(
        @NotBlank String trackSlug,
        @NotNull @Min(1) @Max(12) Integer durationMonths,
        @NotNull @Min(5) @Max(480) Integer dailyStudyMinutes,
        @NotBlank String timeZone,
        @NotNull LocalDate startDate
) {
}
