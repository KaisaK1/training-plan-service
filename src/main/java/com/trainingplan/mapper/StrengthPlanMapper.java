package com.trainingplan.mapper;

import com.trainingplan.dto.StrengthPlanExerciseRequest;
import com.trainingplan.dto.StrengthPlanRequest;
import com.trainingplan.dto.StrengthPlanResponse;
import com.trainingplan.entity.PlanSource;
import com.trainingplan.entity.StrengthPlan;
import com.trainingplan.entity.StrengthPlanExercise;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public class StrengthPlanMapper {
  public static StrengthPlanResponse mapToStrengthPlanResponse(StrengthPlan strengthPlan) {
    return StrengthPlanResponse.builder()
        .externalId(strengthPlan.getExternalId())
        .name(strengthPlan.getName())
        .exercisesCount(strengthPlan.getExercises().size())
        .active(strengthPlan.getActive())
        .build();
  }

  public static List<StrengthPlanResponse> mapToPlanResponseList(List<StrengthPlan> plans) {
    return plans.stream().map(StrengthPlanMapper::mapToStrengthPlanResponse).toList();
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
}
