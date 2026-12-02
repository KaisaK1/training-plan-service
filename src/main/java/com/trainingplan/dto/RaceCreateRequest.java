package com.trainingplan.dto;

import com.trainingplan.entity.ActivityType;
import com.trainingplan.entity.Priority;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDate;
import lombok.Builder;

@Builder
public record RaceCreateRequest(
    @NotNull String name,
    @NotNull LocalDate date,
    @NotNull ActivityType type,
    @NotNull Priority priority,
    @NotNull BigDecimal distance,
    Integer goalTime,
    String location,
    String notes,
    @NotNull boolean adaptTrainingPlan) {}
