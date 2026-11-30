package com.trainingplan.dto;

import lombok.Builder;

import java.math.BigDecimal;

@Builder
public record UpdateStrengthSetRequest(
        BigDecimal weightKg,
        Integer reps,
        Boolean completed
) {}
