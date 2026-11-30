package com.trainingplan.dto;

import com.trainingplan.entity.SessionStatus;
import jakarta.validation.constraints.NotNull;
import lombok.Builder;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Builder
public record StrengthSessionResponse(
        @NotNull UUID externalId,
        @NotNull UUID strengthPlanExternalId,
        @NotNull String planName,
        @NotNull SessionStatus status,
        @NotNull LocalDateTime startedAt,
        LocalDateTime endedAt,
        List<StrengthSessionExerciseResponse> exercises
) {}
