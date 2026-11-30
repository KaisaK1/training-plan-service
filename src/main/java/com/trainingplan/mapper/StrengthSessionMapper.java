package com.trainingplan.mapper;

import com.trainingplan.dto.StrengthSessionExerciseResponse;
import com.trainingplan.dto.StrengthSessionResponse;
import com.trainingplan.dto.StrengthSessionSetResponse;
import com.trainingplan.entity.StrengthSession;
import com.trainingplan.entity.StrengthSessionExercise;
import com.trainingplan.entity.StrengthSessionSet;

import java.util.List;

public class StrengthSessionMapper {
    public static StrengthSessionResponse mapToStrengthSessionResponse(StrengthSession session) {
        return StrengthSessionResponse.builder()
                .externalId(session.getExternalId())
                .strengthPlanExternalId(session.getPlan() != null ? session.getPlan().getExternalId() : null)
                .planName(session.getPlan().getName())
                .status(session.getStatus())
                .startedAt(session.getStartedAt())
                .endedAt(session.getEndedAt())
                .exercises(mapToExerciseResponseList(session.getExercises()))
                .build();
    }

    public static StrengthSessionExerciseResponse mapToStrengthSessionExerciseResponse(StrengthSessionExercise exercise) {
        return StrengthSessionExerciseResponse.builder()
                .externalId(exercise.getExternalId())
                .exerciseExternalId(exercise.getExercise().getExternalId())
                .exerciseName(exercise.getExercise().getName())
                .position(exercise.getPosition())
                .sets(mapToSetList(exercise.getSets()))
                .build();
    }

    public static List<StrengthSessionExerciseResponse> mapToExerciseResponseList(List<StrengthSessionExercise> exercises) {
        return exercises.stream().map(StrengthSessionMapper::mapToStrengthSessionExerciseResponse).toList();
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
}
