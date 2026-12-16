package com.trainingplan.mapper;

import com.trainingplan.dto.Equipment;
import com.trainingplan.dto.ExerciseRequest;
import com.trainingplan.dto.ExerciseResponse;
import com.trainingplan.entity.Exercise;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public class ExerciseMapper {
  public static ExerciseResponse mapToExerciseResponse(Exercise exercise) {
    return ExerciseResponse.builder()
        .externalId(exercise.getExternalId())
        .name(exercise.getName())
        .muscleGroup(exercise.getMuscleGroup())
        .equipment(mapEquipment(exercise.getEquipment()))
        .description(exercise.getDescription())
        .prWeight(exercise.getPrWeightKg())
        .prReps(exercise.getPrReps())
        .prAchievedAt(exercise.getPrAchievedAt())
        .build();
  }

  public static List<ExerciseResponse> mapToExerciseResponseList(List<Exercise> exercises) {
    return exercises.stream().map(ExerciseMapper::mapToExerciseResponse).toList();
  }

  public static Exercise mapToExercise(ExerciseRequest request) {
    return Exercise.builder()
        .externalId(UUID.randomUUID())
        .name(request.name())
        .muscleGroup(request.muscleGroup())
        .equipment(request.equipment() != null ? request.equipment().name() : null)
        .description(request.description())
        .createdAt(Instant.now())
        .build();
  }

  private static Equipment mapEquipment(String equipment) {
    if (equipment == null || equipment.isBlank()) {
      return null;
    }

    return Equipment.valueOf(equipment.trim().toUpperCase().replace(" ", "_"));
  }
}
