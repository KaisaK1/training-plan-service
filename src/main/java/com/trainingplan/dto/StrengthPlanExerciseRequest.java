package com.trainingplan.dto;

import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.UUID;
import lombok.Builder;

@Builder
public record StrengthPlanExerciseRequest(
    UUID externalId,
    @NotNull UUID exerciseExternalId,
    Integer targetSets,
    Integer targetReps,
    BigDecimal targetWeightKg,
    Integer position) {}
