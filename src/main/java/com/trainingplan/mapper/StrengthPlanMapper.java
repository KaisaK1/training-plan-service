package com.trainingplan.mapper;

import com.trainingplan.dto.StrengthPlanExerciseRequest;
import com.trainingplan.dto.StrengthPlanExerciseResponse;
import com.trainingplan.dto.StrengthPlanRequest;
import com.trainingplan.dto.StrengthPlanResponse;
import com.trainingplan.entity.PlanSource;
import com.trainingplan.entity.StrengthPlan;
import com.trainingplan.entity.StrengthPlanExercise;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class StrengthPlanMapper {
  public static StrengthPlanResponse mapToStrengthPlanResponse(
      StrengthPlan strengthPlan, UUID sessionExternalId) {
    return StrengthPlanResponse.builder()
        .externalId(strengthPlan.getExternalId())
        .name(strengthPlan.getName())
        .exercises(mapToPlanExerciseResponseList(strengthPlan.getExercises()))
        .active(strengthPlan.getActive())
        .activeSessionExternalId(sessionExternalId)
        .build();
  }

  public static List<StrengthPlanResponse> mapToPlanResponseList(
      List<StrengthPlan> plans, Map<Long, UUID> activeByPlanId) {
    return plans.stream()
        .map(plan -> mapToStrengthPlanResponse(plan, activeByPlanId.get(plan.getId())))
        .toList();
  }

  public static StrengthPlan mapToStrengthPlan(StrengthPlanRequest request) {
    return StrengthPlan.builder()
        .externalId(UUID.randomUUID())
        .name(request.name())
        .description(request.description())
        .source(PlanSource.MANUAL)
        .createdAt(Instant.now())
        .build();
  }

  public static StrengthPlanExercise mapToStrengthPlanExercise(
      StrengthPlanExerciseRequest request) {
    return StrengthPlanExercise.builder()
        .externalId(UUID.randomUUID())
        .targetSets(request.targetSets() != null ? request.targetSets() : 3)
        .targetReps(request.targetReps() != null ? request.targetReps() : 10)
        .targetWeightKg(request.targetWeightKg())
        .createdAt(Instant.now())
        .build();
  }

  public static StrengthPlanExerciseResponse mapToStrengthPlanExerciseResponse(
      StrengthPlanExercise exercise) {
    return StrengthPlanExerciseResponse.builder()
        .externalId(exercise.getExternalId())
        .exerciseExternalId(exercise.getExercise().getExternalId())
        .name(exercise.getExercise().getName())
        .position(exercise.getPosition())
        .reps(exercise.getTargetReps())
        .sets(exercise.getTargetSets())
        .weightKg(exercise.getTargetWeightKg())
        .muscleGroup(exercise.getExercise().getMuscleGroup())
        .build();
  }

  public static List<StrengthPlanExerciseResponse> mapToPlanExerciseResponseList(
      List<StrengthPlanExercise> exercises) {
    return exercises.stream().map(StrengthPlanMapper::mapToStrengthPlanExerciseResponse).toList();
  }
}
