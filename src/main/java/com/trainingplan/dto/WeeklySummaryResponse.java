package com.trainingplan.dto;

import java.time.LocalDate;
import java.util.Map;
import lombok.Builder;

@Builder
public record WeeklySummaryResponse(
        LocalDate weekStart,
        double[] secondsInHrZone,
        Map<String, Double> secondsByType) {}
