package com.trainingplan.mapper;

import com.trainingplan.client.dto.GarminActivityResponse;
import com.trainingplan.dto.ActivityResponse;
import com.trainingplan.entity.Activity;
import com.trainingplan.entity.ActivityType;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class ActivityMapper {
    public static Activity mapToActivity(GarminActivityResponse response) {
        return Activity.builder()
                .garminActivityId(response.garminActivityId())
                .activityType(mapActivityType(response.activityType().typeKey()))
                .name(response.name())
                .startTime(parseDateTime(response.startTime()))
                .endTime(parseDateTime(response.endTime()))
                .duration(response.duration())
                .movingTime(response.movingDuration())
                .elevationGain(response.elevationGain())
                .calories(response.calories())
                .distance(response.distance())
                .avgHeartRate(response.avgHeartRate())
                .maxHeartRate(response.maxHeartRate())
                .avgPower(response.avgPower())
                .normPower(response.normPower())
                .maxPower(response.maxPower())
                .avgSpeed(response.avgSpeed())
                .aerobicTe(response.aerobicTe())
                .anaerobicTe(response.anaerobicTe())
                .trainingEffectLabel(response.trainingEffectLabel())
                .garminLoad(response.garminLoad())
                .tss(response.tss())
                .intensityFactor(response.intensityFactor())
                .hrZoneSeconds(zones(response.hrZone1(), response.hrZone2(), response.hrZone3(), response.hrZone4(), response.hrZone5()))
                .powerZoneSeconds(zones(response.pwrZone1(), response.pwrZone2(), response.pwrZone3(),  response.pwrZone4(), response.pwrZone5(),  response.pwrZone6(), response.pwrZone7()))
                .createdAt(LocalDateTime.now())
                .build();
    }

    public static ActivityResponse mapToActivityResponse(Activity activity) {
        return ActivityResponse.builder()
                .garminActivityId(String.valueOf(activity.getGarminActivityId()))
                .activityType(activity.getActivityType())
                .name(activity.getName())
                .startTime(activity.getStartTime())
                .duration(activity.getDuration())
                .avgHeartRate(activity.getAvgHeartRate())
                .maxHeartRate(activity.getMaxHeartRate())
                .avgPower(activity.getAvgPower())
                .avgSpeed(activity.getAvgSpeed())
                .distance(activity.getDistance())
                .secondsInHrZone(activity.getHrZoneSeconds())
                .secondsInPwrZone(activity.getPowerZoneSeconds())
                .endTime(activity.getEndTime())
                .exercises(activity.getStrengthSession() != null ?
                        StrengthSessionMapper.mapToExerciseResponseList(activity.getStrengthSession().getExercises()) : List.of())
                .build();
    }

    public static List<ActivityResponse> mapToActivityResponseList(List<Activity> activities) {
        return activities.stream().map(ActivityMapper::mapToActivityResponse).toList();
    }

    private static ActivityType mapActivityType(String key) {
        if (key == null) return ActivityType.OTHER;
        return switch (key) {
            case "running", "trail_running", "treadmill_running", "track_running" -> ActivityType.RUNNING;
            case "cycling", "road_biking", "indoor_cycling", "mountain_biking", "gravel_cycling", "virtual_ride"
                    -> ActivityType.CYCLING;
            case "strength_training" -> ActivityType.STRENGTH_TRAINING;
            case "walking" -> ActivityType.WALKING;
            case "hiking" -> ActivityType.HIKING;
            case "swimming" -> ActivityType.SWIMMING;
            default -> {
                if (key.contains("skiing_ws")) yield ActivityType.XC_SKIING;
                yield ActivityType.OTHER;
            }
        };
    }

    private static Integer[] zones(Double... seconds) {
        Integer[] out = new Integer[seconds.length];
        boolean hasData = false;
        for (int i = 0; i < seconds.length; i++) {
            if (seconds[i] != null) {
                hasData = true;
                out[i] = (int) Math.round(seconds[i]);
            } else {
                out[i] = 0;
            }
        }
        return hasData ? out : null;
    }

    private static LocalDateTime parseDateTime(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }

        return LocalDateTime.parse(
                value,
                DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss")
        );
    }
}
