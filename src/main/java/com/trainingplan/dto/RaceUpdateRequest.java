package com.trainingplan.dto;

import com.trainingplan.entity.Priority;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.LocalDate;
import lombok.Builder;

@Builder
public record RaceUpdateRequest(
    @Size(max = 255, message = "Race name can't exceed 255 characters") String name,
    LocalDate date,
    Priority priority,
    @DecimalMin(value = "0.0") BigDecimal distance,
    @Min(0) Integer goalTime,
    String location,
    String notes,
    Boolean adaptTrainingPlan) {}
