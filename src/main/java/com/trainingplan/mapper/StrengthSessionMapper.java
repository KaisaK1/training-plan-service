package com.trainingplan.mapper;

import com.trainingplan.dto.*;
import com.trainingplan.entity.*;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class StrengthSessionMapper {
  public static StrengthSessionResponse mapToStrengthSessionResponse(
      StrengthSession session,
      Map<UUID, Map<Integer, StrengthSessionSet>> previousSets,
      List<StrengthSessionExerciseResponse> previousExercises) {
    return StrengthSessionResponse.builder()
        .externalId(session.getExternalId())
        .strengthPlanExternalId(session.getPlan().getExternalId())
        .planName(session.getPlan().getName())
        .status(session.getStatus())
        .startedAt(session.getStartedAt())
        .endedAt(session.getEndedAt())
        .exercises(mapToExerciseResponseList(session.getExercises(), previousSets))
        .previousExercises(previousExercises)
        .notes(session.getNotes())
        .build();
  }

  public static StrengthSessionResponse mapToStrengthSessionResponse(StrengthSession session) {
    return mapToStrengthSessionResponse(session, Map.of(), List.of());
  }

  public static List<StrengthSessionResponse> mapToStrengthSessionResponseList(
      List<StrengthSession> sessions) {
    return sessions.stream().map(StrengthSessionMapper::mapToStrengthSessionResponse).toList();
  }

  public static List<StrengthSessionExerciseResponse> mapToExerciseResponseList(
      List<StrengthSessionExercise> exercises,
      Map<UUID, Map<Integer, StrengthSessionSet>> previousSets) {
    return exercises.stream()
        .map(
            exercise ->
                mapToStrengthSessionExerciseResponse(
                    exercise,
                    previousSets.getOrDefault(exercise.getExercise().getExternalId(), Map.of())))
        .toList();
  }

  public static List<StrengthSessionExerciseResponse> mapToExerciseResponseList(
      List<StrengthSessionExercise> exercises) {
    return mapToExerciseResponseList(exercises, Map.of());
  }

  public static StrengthSessionExerciseResponse mapToStrengthSessionExerciseResponse(
      StrengthSessionExercise exercise, Map<Integer, StrengthSessionSet> previousSets) {
    return StrengthSessionExerciseResponse.builder()
        .externalId(exercise.getExternalId())
        .exercise(ExerciseMapper.mapToExerciseResponse(exercise.getExercise()))
        .position(exercise.getPosition())
        .sets(mapToSetList(exercise.getSets(), previousSets))
        .previousWeightKg(exercise.getPreviousWeightKg())
        .suggestionType(exercise.getSuggestion())
        .build();
  }

  public static List<StrengthSessionSetResponse> mapToSetList(
      List<StrengthSessionSet> sets, Map<Integer, StrengthSessionSet> previousSets) {
    return sets.stream()
        .map(set -> mapToStrengthSessionSetResponse(set, previousSets.get(set.getSetNumber())))
        .toList();
  }

  public static StrengthSessionSetResponse mapToStrengthSessionSetResponse(
      StrengthSessionSet set, StrengthSessionSet previousSet) {
    return StrengthSessionSetResponse.builder()
        .externalId(set.getExternalId())
        .setNumber(set.getSetNumber())
        .weightKg(set.getWeightKg())
        .reps(set.getReps())
        .completed(set.getDone())
        .previousWeightKg(previousSet != null ? previousSet.getWeightKg() : null)
        .previousReps(previousSet != null ? previousSet.getReps() : null)
        .build();
  }

  public static StrengthSessionSetResponse mapToStrengthSessionSetResponse(StrengthSessionSet set) {
    return mapToStrengthSessionSetResponse(set, null);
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
