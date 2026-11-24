package com.trainingplan.dto;

import java.time.LocalDate;
import java.util.Map;

import com.trainingplan.entity.ActivityType;
import lombok.Builder;

@Builder
public record WeeklySummaryResponse(
        LocalDate weekStart,
        double[] secondsInHrZone,
        Map<ActivityType, Double> secondsByType) {}
