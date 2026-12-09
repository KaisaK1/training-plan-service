package com.trainingplan.dto;

import jakarta.validation.constraints.NotNull;
import java.util.List;
import java.util.UUID;
import lombok.Builder;

@Builder
public record StrengthPlanResponse(
    @NotNull UUID externalId,
    @NotNull String name,
    List<StrengthPlanExerciseResponse> exercises,
    @NotNull boolean active,
    UUID activeSessionExternalId) {}
