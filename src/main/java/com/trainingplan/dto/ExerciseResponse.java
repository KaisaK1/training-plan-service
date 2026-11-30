package com.trainingplan.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Builder;

import java.util.UUID;

@Builder
public record ExerciseResponse(
        @NotNull UUID externalId,
        String name,
        String muscleGroup,
        String equipment,
        String description
) {}
