package com.trainingplan.dto;

import com.trainingplan.entity.ActivityType;
import java.time.LocalDate;
import java.util.Map;
import lombok.Builder;

@Builder
public record WeeklySummaryResponse(
    LocalDate weekStart, double[] secondsInHrZone, Map<ActivityType, TypeSummary> typeSummary) {}
