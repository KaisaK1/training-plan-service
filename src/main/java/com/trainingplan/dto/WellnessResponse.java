package com.trainingplan.dto;

import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDate;
import lombok.Builder;

@Builder
public record WellnessResponse(
    @NotNull LocalDate date,
    Short restingHeartRate,
    BigDecimal hrvOvernightAvg,
    String hrvStatus,
    Integer sleepSeconds,
    Short stressAvg,
    Integer steps) {}
