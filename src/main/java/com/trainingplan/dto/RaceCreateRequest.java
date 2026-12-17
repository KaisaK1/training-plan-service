package com.trainingplan.dto;

import com.trainingplan.entity.ActivityType;
import com.trainingplan.entity.Priority;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import lombok.Builder;

@Builder
public record RaceCreateRequest(
    @NotEmpty @Size(max = 255, message = "Race name can't exceed 255 characters") String name,
    @NotNull LocalDate date,
    @NotNull ActivityType type,
    @NotNull Priority priority,
    @NotNull @DecimalMin(value = "0.0") BigDecimal distance,
    @Min(0) Integer goalTime,
    String location,
    String notes,
    @NotNull boolean adaptTrainingPlan) {}
