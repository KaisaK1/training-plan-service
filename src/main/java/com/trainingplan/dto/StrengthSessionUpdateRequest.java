package com.trainingplan.dto;

import jakarta.validation.constraints.Size;
import lombok.Builder;

@Builder
public record StrengthSessionUpdateRequest(
    @Size(max = 500, message = "Notes can't exceed 500 characters") String notes) {}
