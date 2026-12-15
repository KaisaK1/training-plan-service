package com.trainingplan.dto;

import com.trainingplan.entity.ActivityType;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import lombok.Builder;

@Builder
public record ActivityResponse(
    @NotNull String garminActivityId,
    ActivityType activityType,
    String name,
    BigDecimal movingTime,
    Short avgHeartRate,
    Short maxHeartRate,
    Short avgPower,
    BigDecimal avgSpeed,
    Double distance,
    Integer[] secondsInHrZone,
    Integer[] secondsInPwrZone,
    @NotNull Instant startTime,
    Instant endTime,
    List<StrengthSessionExerciseResponse> exercises,
    UUID strengthSessionExternalId) {}
