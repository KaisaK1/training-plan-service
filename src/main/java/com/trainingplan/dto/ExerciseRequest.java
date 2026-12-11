package com.trainingplan.dto;

import jakarta.validation.constraints.NotNull;
import lombok.Builder;

@Builder
public record ExerciseRequest(
    @NotNull String name, String muscleGroup, Equipment equipment, String description) {}
