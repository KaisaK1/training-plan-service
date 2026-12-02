package com.trainingplan.dto;

import com.trainingplan.entity.ActivityType;
import com.trainingplan.entity.Priority;
import com.trainingplan.entity.RaceStatus;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;
import lombok.Builder;

@Builder
public record RaceResponse(
    @NotNull UUID externalId,
    @NotNull String name,
    @NotNull LocalDate date,
    @NotNull ActivityType type,
    @NotNull Priority priority,
    @NotNull RaceStatus status,
    @NotNull BigDecimal distance,
    Integer goalTime,
    String location,
    String notes,
    @NotNull boolean adaptTrainingPlan) {}
