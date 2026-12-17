package com.trainingplan.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.UUID;
import lombok.Builder;

@Builder
public record StrengthPlanExerciseRequest(
    UUID externalId,
    @NotNull UUID exerciseExternalId,
    @NotNull @Min(0) Integer targetSets,
    @NotNull @Min(0) Integer targetReps,
    @DecimalMin(value = "0.0") BigDecimal targetWeightKg,
    @Min(0) Integer position) {}
