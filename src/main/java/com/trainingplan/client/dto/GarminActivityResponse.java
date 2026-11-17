package com.trainingplan.client.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;

import java.math.BigDecimal;

@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
public record GarminActivityResponse(
        @JsonProperty("activityId") Long garminActivityId,
        @JsonProperty("activityName") String name,
        @JsonProperty("startTimeGMT") String startTime,
        @JsonProperty("endTimeGMT") String endTime,
        @JsonProperty GarminActivityType activityType,
        @JsonProperty BigDecimal duration,
        @JsonProperty BigDecimal movingDuration,
        @JsonProperty Double elevationGain,
        @JsonProperty Integer calories,
        @JsonProperty Double distance,
        @JsonProperty("averageHR") Short avgHeartRate,
        @JsonProperty("maxHR") Short maxHeartRate,
        @JsonProperty Short avgPower,
        @JsonProperty BigDecimal normPower,
        @JsonProperty Short maxPower,
        @JsonProperty("averageSpeed") BigDecimal avgSpeed,
        @JsonProperty("hrTimeInZone_1") Double hrZone1,
        @JsonProperty("hrTimeInZone_2") Double hrZone2,
        @JsonProperty("hrTimeInZone_3") Double hrZone3,
        @JsonProperty("hrTimeInZone_4") Double hrZone4,
        @JsonProperty("hrTimeInZone_5") Double hrZone5,
        @JsonProperty("powerTimeInZone_1") Double pwrZone1,
        @JsonProperty("powerTimeInZone_2") Double pwrZone2,
        @JsonProperty("powerTimeInZone_3") Double pwrZone3,
        @JsonProperty("powerTimeInZone_4") Double pwrZone4,
        @JsonProperty("powerTimeInZone_5") Double pwrZone5,
        @JsonProperty("powerTimeInZone_6") Double pwrZone6,
        @JsonProperty("powerTimeInZone_7") Double pwrZone7,
        @JsonProperty("aerobicTrainingEffect") BigDecimal aerobicTe,
        @JsonProperty("anaerobicTrainingEffect") BigDecimal anaerobicTe,
        @JsonProperty String trainingEffectLabel,
        @JsonProperty("activityTrainingLoad") BigDecimal garminLoad,
        @JsonProperty("trainingStressScore") BigDecimal tss,
        @JsonProperty BigDecimal intensityFactor) {
}

