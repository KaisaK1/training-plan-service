package com.trainingplan.dto;

import com.trainingplan.entity.SessionStatus;
import jakarta.validation.constraints.NotNull;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import lombok.Builder;

@Builder
public record StrengthSessionResponse(
    @NotNull UUID externalId,
    @NotNull UUID strengthPlanExternalId,
    @NotNull String planName,
    @NotNull SessionStatus status,
    @NotNull Instant startedAt,
    Instant endedAt,
    List<StrengthSessionExerciseResponse> exercises,
    List<StrengthSessionExerciseResponse> previousExercises,
    String notes) {}
