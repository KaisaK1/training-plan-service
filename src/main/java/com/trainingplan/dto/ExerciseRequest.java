package com.trainingplan.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.Size;
import lombok.Builder;

@Builder
public record ExerciseRequest(
    @NotEmpty @Size(max = 255, message = "Exercise name can't exceed 255 characters") String name,
    @Size(max = 255, message = "Muscle group can't exceed 255 characters") String muscleGroup,
    Equipment equipment,
    String description) {}
