package com.trainingplan.dto;

import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.UUID;
import lombok.Builder;

@Builder
public record StrengthSessionSetResponse(
    @NotNull UUID externalId,
    @NotNull Integer setNumber,
    @NotNull BigDecimal weightKg,
    @NotNull Integer reps,
    @NotNull boolean completed,
    BigDecimal previousWeightKg,
    Integer previousReps) {}
