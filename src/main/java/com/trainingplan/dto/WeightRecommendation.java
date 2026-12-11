package com.trainingplan.dto;

import com.trainingplan.entity.SuggestionType;
import java.math.BigDecimal;
import lombok.Builder;

@Builder
public record WeightRecommendation(
    BigDecimal weightKg, BigDecimal previousWeightKg, int reps, SuggestionType type) {}
