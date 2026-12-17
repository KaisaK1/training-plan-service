package com.trainingplan.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import java.util.List;
import lombok.Builder;

@Builder
public record StrengthPlanRequest(
    @NotEmpty @Size(max = 255, message = "Strength plan name can't exceed 255 characters")
        String name,
    String description,
    @NotEmpty List<@Valid StrengthPlanExerciseRequest> exerciseRequests) {}
