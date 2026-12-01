package com.trainingplan.dto;

import jakarta.validation.constraints.NotNull;
import java.util.List;
import java.util.UUID;
import lombok.Builder;

@Builder
public record StrengthSessionExerciseResponse(
    @NotNull UUID externalId,
    @NotNull UUID exerciseExternalId,
    @NotNull String exerciseName,
    @NotNull Integer position,
    List<StrengthSessionSetResponse> sets) {}
