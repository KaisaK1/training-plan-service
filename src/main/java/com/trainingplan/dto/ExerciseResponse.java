package com.trainingplan.dto;

import jakarta.validation.constraints.NotNull;
import java.util.UUID;
import lombok.Builder;

@Builder
public record ExerciseResponse(
    @NotNull UUID externalId,
    @NotNull String name,
    String muscleGroup,
    Equipment equipment,
    String description) {}
