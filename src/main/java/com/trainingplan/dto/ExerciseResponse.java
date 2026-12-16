package com.trainingplan.dto;

import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.Date;
import java.util.UUID;
import lombok.Builder;

@Builder
public record ExerciseResponse(
    @NotNull UUID externalId,
    @NotNull String name,
    String muscleGroup,
    Equipment equipment,
    String description,
    BigDecimal prWeight,
    Integer prReps,
    Date prAchievedAt) {}
