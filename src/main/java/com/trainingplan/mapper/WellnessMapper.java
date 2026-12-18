package com.trainingplan.mapper;

import com.trainingplan.client.dto.GarminHrvResponse;
import com.trainingplan.client.dto.GarminWellnessResponse;
import com.trainingplan.dto.WellnessResponse;
import com.trainingplan.entity.DailyWellness;
import java.time.Instant;
import java.util.List;

public class WellnessMapper {
  public static DailyWellness mapToDailyWellness(
      GarminHrvResponse hrv, GarminWellnessResponse wellness) {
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
        .createdAt(Instant.now())
        .build();
  }

  public static WellnessResponse mapToWellnessResponse(DailyWellness dailyWellness) {
    return WellnessResponse.builder()
        .date(dailyWellness.getDate())
        .restingHeartRate(dailyWellness.getRestingHr())
        .hrvOvernightAvg(dailyWellness.getHrvOvernightAvg())
        .hrvStatus(dailyWellness.getHrvStatus())
        .sleepSeconds(dailyWellness.getSleepSeconds())
        .stressAvg(dailyWellness.getStressAvg())
        .steps(dailyWellness.getSteps())
        .build();
  }

  public static List<WellnessResponse> mapToWellnessResponseList(List<DailyWellness> data) {
    return data.stream().map(WellnessMapper::mapToWellnessResponse).toList();
  }
}
