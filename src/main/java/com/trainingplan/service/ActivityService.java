package com.trainingplan.service;

import java.time.*;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import com.trainingplan.client.dto.GarminActivityResponse;
import com.trainingplan.dto.WeeklySummaryResponse;
import com.trainingplan.entity.Activity;
import com.trainingplan.mapper.ActivityMapper;
import com.trainingplan.repository.ActivityRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ActivityService {

    private final ActivityRepository activityRepository;

    public WeeklySummaryResponse getWeeklySummary(LocalDate weekStart) {

        if (weekStart.getDayOfWeek() != DayOfWeek.MONDAY) {
            throw new IllegalArgumentException("Week start must be a Monday");
        }

        LocalDate nextWeek = weekStart.plusWeeks(1);
        LocalDateTime from = weekStart.atStartOfDay();
        LocalDateTime to = nextWeek.atStartOfDay();
        LocalDateTime now = LocalDateTime.now(ZoneOffset.UTC);

        if (to.isAfter(now)) {
            to = now;
        }

        List<Activity> activities = activityRepository
                .findByStartTimeGreaterThanEqualAndStartTimeLessThanOrderByStartTimeAsc(from, to);

        double[] hrZones = new double[5];
        Map<String, Double> secondsByType = new HashMap<>();

        for (Activity activity : activities) {
            Integer[] activityZones = activity.getHrZoneSeconds();

            if (activityZones != null) {
                for (int i = 0; i < Math.min(activityZones.length, 5); i++) {
                    hrZones[i] += activityZones[i] == null ? 0 : activityZones[i];
                }
            }

            double movingSeconds = activity.getMovingTime() != null
                    ? activity.getMovingTime().doubleValue()
                    : 0;

            String type = activity.getActivityType() != null
                    ? activity.getActivityType().name()
                    : "OTHER";

            secondsByType.merge(type, movingSeconds, Double::sum);
        }

        return WeeklySummaryResponse.builder()
                .weekStart(weekStart)
                .secondsInHrZone(hrZones)
                .secondsByType(secondsByType)
                .build();
    }

    @Transactional
    public void saveOrUpdate(GarminActivityResponse response) {

        Activity activity = activityRepository
                .findByGarminActivityId(response.garminActivityId())
                .orElseGet(Activity::new);

        Activity mapped = ActivityMapper.mapToActivity(response);

        mapped.setId(activity.getId());

        activityRepository.save(mapped);
    }
}