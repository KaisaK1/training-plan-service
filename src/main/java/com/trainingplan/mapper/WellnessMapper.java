package com.trainingplan.mapper;

import com.trainingplan.client.dto.GarminHrvResponse;
import com.trainingplan.client.dto.GarminWellnessResponse;
import com.trainingplan.entity.DailyWellness;

import java.time.LocalDateTime;

public class WellnessMapper {
    public static DailyWellness mapToDailyWellness(GarminHrvResponse hrv, GarminWellnessResponse wellness) {
        return DailyWellness.builder()
                .date(wellness.date())
                .restingHr(wellness.restingHr())
                .hrvOvernightAvg(hrv.hrvSummary().hrvOvernightAvg())
                .hrvStatus(hrv.hrvSummary().hrvStatus())
                .sleepSeconds(wellness.sleepSeconds())
                .bodyBatteryHigh(wellness.bodyBatteryHigh())
                .bodyBatteryLow(wellness.bodyBatteryLow())
                .stressAvg(wellness.stressAvg())
                .steps(wellness.steps())
                .createdAt(LocalDateTime.now())
                .build();
    }
}
