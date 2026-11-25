package com.trainingplan.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Builder;

import java.util.UUID;

@Builder
public record StrengthPlanResponse(
        @NotNull UUID externalId,
        @NotNull String name,
        int exercisesCount
) {}

