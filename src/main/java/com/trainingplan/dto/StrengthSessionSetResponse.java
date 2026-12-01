package com.trainingplan.dto;

import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.UUID;
import lombok.Builder;

@Builder
public record StrengthSessionSetResponse(
    @NotNull UUID externalId,
    Integer setNumber,
    BigDecimal weightKg,
    Integer reps,
    boolean completed) {}
