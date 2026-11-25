package com.trainingplan.mapper;

import com.trainingplan.dto.StrengthPlanResponse;
import com.trainingplan.entity.StrengthPlan;

import java.util.List;

public class StrengthPlanMapper {
    public static StrengthPlanResponse mapToStrengthPlanResponse(StrengthPlan strengthPlan) {
        return StrengthPlanResponse.builder()
                .externalId(strengthPlan.getExternalId())
                .name(strengthPlan.getName())
                .exercisesCount(strengthPlan.getExercises().size())
                .build();
    }

    public static List<StrengthPlanResponse> mapToPlanResponseList(List<StrengthPlan> plans) {
        return plans.stream().map(StrengthPlanMapper::mapToStrengthPlanResponse).toList();
    }
}
