package com.trainingplan.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import java.math.BigDecimal;
import lombok.Builder;

@Builder
public record StrengthSetUpdateRequest(
    @DecimalMin(value = "0.0") BigDecimal weightKg, @Min(0) Integer reps, Boolean completed) {}
