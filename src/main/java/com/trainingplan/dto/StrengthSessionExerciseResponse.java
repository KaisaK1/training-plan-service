package com.trainingplan.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Builder;

import java.util.List;
import java.util.UUID;

@Builder
public record StrengthSessionExerciseResponse(
        @NotNull UUID externalId,
        @NotNull UUID exerciseExternalId,
        @NotNull String exerciseName,
        Integer position,
        List<StrengthSessionSetResponse> sets
) {}
