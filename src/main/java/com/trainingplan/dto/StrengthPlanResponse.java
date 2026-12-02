package com.trainingplan.dto;

import jakarta.validation.constraints.NotNull;
import java.util.UUID;
import lombok.Builder;

@Builder
public record StrengthPlanResponse(
    @NotNull UUID externalId, @NotNull String name, int exercisesCount, @NotNull boolean active) {}
