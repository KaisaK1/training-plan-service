package com.trainingplan.dto;

import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.UUID;
import lombok.Builder;

@Builder
public record StrengthPlanExerciseResponse(
    @NotNull UUID externalId,
    @NotNull UUID exerciseExternalId,
    @NotNull String name,
    Integer position,
    @NotNull Integer sets,
    @NotNull Integer reps,
    BigDecimal weightKg,
    String muscleGroup) {}
