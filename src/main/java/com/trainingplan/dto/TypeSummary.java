package com.trainingplan.dto;

import lombok.Builder;

@Builder
public record TypeSummary(Double seconds, Double distance, Integer count) {}
