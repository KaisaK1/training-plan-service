package com.trainingplan.client.dto;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Builder;

import java.math.BigDecimal;

@Builder
@JsonIgnoreProperties(ignoreUnknown = true)
public record GarminHrvResponse(
        @JsonProperty("hrvSummary") HrvSummary hrvSummary
) {
    @Builder
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record HrvSummary(
            @JsonProperty("lastNightAvg") BigDecimal hrvOvernightAvg,
            @JsonProperty("status") String hrvStatus
    ) {
    }
}
