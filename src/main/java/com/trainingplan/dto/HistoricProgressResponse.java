package com.trainingplan.dto;

import java.time.LocalDate;
import lombok.Builder;

@Builder
public record HistoricProgressResponse(
        LocalDate weekStart,
        Double totalTrainingSeconds) {}
