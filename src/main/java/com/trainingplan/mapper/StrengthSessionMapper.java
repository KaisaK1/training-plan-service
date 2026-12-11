package com.trainingplan.mapper;

import com.trainingplan.dto.StrengthSessionExerciseResponse;
import com.trainingplan.dto.StrengthSessionResponse;
import com.trainingplan.dto.StrengthSessionSetResponse;
import com.trainingplan.entity.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public class StrengthSessionMapper {
  public static StrengthSessionResponse mapToStrengthSessionResponse(StrengthSession session) {
    return StrengthSessionResponse.builder()
        .externalId(session.getExternalId())
        .strengthPlanExternalId(session.getPlan().getExternalId())
        .planName(session.getPlan().getName())
        .status(session.getStatus())
        .startedAt(session.getStartedAt())
        .endedAt(session.getEndedAt())
        .exercises(mapToExerciseResponseList(session.getExercises()))
        .build();
  }

  public static StrengthSessionExerciseResponse mapToStrengthSessionExerciseResponse(
      StrengthSessionExercise exercise) {
    return StrengthSessionExerciseResponse.builder()
        .externalId(exercise.getExternalId())
        .exerciseExternalId(exercise.getExercise().getExternalId())
        .exerciseName(exercise.getExercise().getName())
        .position(exercise.getPosition())
        .sets(mapToSetList(exercise.getSets()))
        .previousWeightKg(exercise.getPreviousWeightKg())
        .suggestionType(exercise.getSuggestion())
        .build();
  }

  public static List<StrengthSessionExerciseResponse> mapToExerciseResponseList(
      List<StrengthSessionExercise> exercises) {
    return exercises.stream()
        .map(StrengthSessionMapper::mapToStrengthSessionExerciseResponse)
        .toList();
  }

  public static StrengthSessionSetResponse mapToStrengthSessionSetResponse(StrengthSessionSet set) {
    return StrengthSessionSetResponse.builder()
        .externalId(set.getExternalId())
        .setNumber(set.getSetNumber())
        .weightKg(set.getWeightKg())
        .reps(set.getReps())
        .completed(set.getDone())
        .build();
  }

  public static List<StrengthSessionSetResponse> mapToSetList(List<StrengthSessionSet> sets) {
    return sets.stream().map(StrengthSessionMapper::mapToStrengthSessionSetResponse).toList();
  }

  public static StrengthSessionSet mapToStrengthSessionSet(
      StrengthSessionExercise exercise, Integer setNumber, BigDecimal weightKg, Integer reps) {
    return StrengthSessionSet.builder()
        .sessionExercise(exercise)
        .setNumber(setNumber)
        .weightKg(weightKg != null ? weightKg : BigDecimal.ZERO)
        .reps(reps)
        .done(false)
        .completedAt(null)
        .externalId(UUID.randomUUID())
        .createdAt(Instant.now())
        .build();
  }

  public static StrengthSession mapToStrengthSession(StrengthPlan plan) {
    return StrengthSession.builder()
        .externalId(UUID.randomUUID())
        .plan(plan)
        .startedAt(Instant.now())
        .status(SessionStatus.IN_PROGRESS)
        .createdAt(Instant.now())
        .build();
  }

  public static StrengthSessionExercise mapToStrengthSessionExercise(
      StrengthPlanExercise exercise, StrengthSession session) {
    return StrengthSessionExercise.builder()
        .externalId(UUID.randomUUID())
        .session(session)
        .exercise(exercise.getExercise())
        .position(exercise.getPosition())
        .createdAt(Instant.now())
        .build();
  }
}
