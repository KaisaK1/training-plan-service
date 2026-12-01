package com.trainingplan.client.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import java.time.LocalDate;
import lombok.Builder;

@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
public record GarminWellnessResponse(
    @JsonProperty("calendarDate") LocalDate date,
    @JsonProperty("restingHeartRate") Short restingHr,
    @JsonProperty("sleepingSeconds") Integer sleepSeconds,
    @JsonProperty("bodyBatteryHighestValue") Short bodyBatteryHigh,
    @JsonProperty("bodyBatteryLowestValue") Short bodyBatteryLow,
    @JsonProperty("averageStressLevel") Short stressAvg,
    @JsonProperty("totalSteps") Integer steps) {}
