package com.trainingplan.dto;

import com.trainingplan.entity.SuggestionType;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.util.List;
import java.util.UUID;
import lombok.Builder;

@Builder
public record StrengthSessionExerciseResponse(
    @NotNull UUID externalId,
    @NotNull UUID exerciseExternalId,
    @NotNull String exerciseName,
    @NotNull Integer position,
    String muscleGroup,
    List<StrengthSessionSetResponse> sets,
    SuggestionType suggestionType,
    BigDecimal previousWeightKg) {}
