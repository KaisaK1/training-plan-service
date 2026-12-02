package com.trainingplan.dto;

import com.trainingplan.entity.Priority;
import java.math.BigDecimal;
import java.time.LocalDate;
import lombok.Builder;

@Builder
public record RaceUpdateRequest(
    String name,
    LocalDate date,
    Priority priority,
    BigDecimal distance,
    Integer goalTime,
    String location,
    String notes,
    Boolean adaptTrainingPlan) {}
