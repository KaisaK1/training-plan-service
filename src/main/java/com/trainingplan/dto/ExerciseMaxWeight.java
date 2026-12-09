package com.trainingplan.dto;

import java.math.BigDecimal;
import java.util.UUID;

public record ExerciseMaxWeight(UUID exerciseExternalId, BigDecimal maxWeight) {}
