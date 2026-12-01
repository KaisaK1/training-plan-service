package com.trainingplan.dto;

import java.math.BigDecimal;
import lombok.Builder;

@Builder
public record UpdateStrengthSetRequest(BigDecimal weightKg, Integer reps, Boolean completed) {}
