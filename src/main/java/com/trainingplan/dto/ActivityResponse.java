package com.trainingplan.dto;

import com.trainingplan.entity.ActivityType;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Builder
public record ActivityResponse(
        @NotNull String garminActivityId,
        ActivityType activityType,
        String name,
        @NotNull BigDecimal duration,
        Short avgHeartRate,
        Short maxHeartRate,
        Short avgPower,
        BigDecimal avgSpeed,
        Double distance,
        Integer[] secondsInHrZone,
        Integer[] secondsInPwrZone,
        @NotNull LocalDateTime startTime,
        LocalDateTime endTime,
        List<StrengthSessionExerciseResponse> exercises
) { }
