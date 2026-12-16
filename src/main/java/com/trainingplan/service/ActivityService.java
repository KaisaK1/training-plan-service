package com.trainingplan.service;

import com.trainingplan.client.dto.GarminActivityResponse;
import com.trainingplan.dto.ActivityResponse;
import com.trainingplan.dto.HistoricProgressResponse;
import com.trainingplan.dto.TypeSummary;
import com.trainingplan.dto.WeeklySummaryResponse;
import com.trainingplan.entity.Activity;
import com.trainingplan.entity.ActivityType;
import com.trainingplan.mapper.ActivityMapper;
import com.trainingplan.repository.ActivityRepository;
import java.time.*;
import java.time.temporal.TemporalAdjusters;
import java.util.*;
import java.util.stream.Collectors;
import java.util.stream.IntStream;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ActivityService {

  private final ActivityRepository activityRepository;
  private final ActivityMatchingService activityMatchingService;

  public WeeklySummaryResponse getWeeklySummary(LocalDate weekStart) {

    if (weekStart.getDayOfWeek() != DayOfWeek.MONDAY) {
      throw new IllegalArgumentException("Week start must be a Monday");
    }

    LocalDate nextWeek = weekStart.plusWeeks(1);
    Instant from = weekStart.atStartOfDay(ZoneOffset.UTC).toInstant();
    Instant to = nextWeek.atStartOfDay(ZoneOffset.UTC).toInstant();
    Instant now = Instant.now();

    if (to.isAfter(now)) {
      to = now;
    }

    List<Activity> activities =
        activityRepository.findByStartTimeGreaterThanEqualAndStartTimeLessThanOrderByStartTimeAsc(
            from, to);

    double[] hrZones = new double[6];
    Map<ActivityType, TypeSummary> typeSummary = new HashMap<>();

    for (Activity activity : activities) {
      Integer[] activityZones = activity.getHrZoneSeconds();
      double secondsInZones = 0;

      if (activityZones != null) {
        for (int i = 0; i < Math.min(activityZones.length, 5); i++) {
          double seconds = activityZones[i] == null ? 0 : activityZones[i];

          hrZones[i] += seconds;
          secondsInZones += seconds;
        }
      }

      double movingSeconds =
          activity.getMovingTime() != null ? activity.getMovingTime().doubleValue() : 0;

      double secondsOutsideZones = Math.max(0, movingSeconds - secondsInZones);
      hrZones[5] += secondsOutsideZones;

      ActivityType type =
          activity.getActivityType() != null ? activity.getActivityType() : ActivityType.OTHER;

      double distance = activity.getDistance() != null ? activity.getDistance() : 0;

      typeSummary.merge(type, new TypeSummary(movingSeconds, distance, 1), this::combine);
    }

    return WeeklySummaryResponse.builder()
        .weekStart(weekStart)
        .secondsInHrZone(hrZones)
        .typeSummary(typeSummary)
        .build();
  }

  private TypeSummary combine(TypeSummary a, TypeSummary b) {
    return new TypeSummary(
        a.seconds() + b.seconds(), a.distance() + b.distance(), a.count() + b.count());
  }

  @Transactional
  public void saveOrUpdate(GarminActivityResponse response) {

    Activity activity =
        activityRepository
            .findByGarminActivityId(response.garminActivityId())
            .orElseGet(Activity::new);

    Activity mapped = ActivityMapper.mapToActivity(response);

    mapped.setId(activity.getId());

    activityRepository.save(mapped);

    activityMatchingService.match(activity);
  }

  public List<HistoricProgressResponse> getHistoricProgress() {
    ZoneOffset zone = ZoneOffset.UTC;
    LocalDate currentMonday =
        LocalDate.now(zone).with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY));

    LocalDate from = currentMonday.minusWeeks(11);
    LocalDate to = currentMonday.plusWeeks(1);

    Instant fromInstant = from.atStartOfDay(zone).toInstant();
    Instant toInstant = to.atStartOfDay(zone).toInstant();

    List<Activity> activities =
        activityRepository.findByStartTimeGreaterThanEqualAndStartTimeLessThanOrderByStartTimeAsc(
            fromInstant, toInstant);

    Map<LocalDate, Double> weeklyTotals =
        activities.stream()
            .collect(
                Collectors.groupingBy(
                    activity ->
                        activity
                            .getStartTime()
                            .atOffset(zone)
                            .toLocalDate()
                            .with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY)),
                    Collectors.summingDouble(activity -> activity.getMovingTime().doubleValue())));

    return IntStream.range(0, 12)
        .mapToObj(
            i -> {
              LocalDate weekStart = from.plusWeeks(i);

              return HistoricProgressResponse.builder()
                  .weekStart(weekStart)
                  .totalTrainingSeconds(weeklyTotals.getOrDefault(weekStart, 0.0))
                  .build();
            })
        .toList();
  }

  public List<ActivityResponse> getActivitiesForTimeRange(Instant start, Instant end) {
    if (start.isAfter(end)) {
      throw new IllegalArgumentException("Start time must be before end time");
    }

    List<Activity> activities =
        activityRepository.findByStartTimeGreaterThanEqualAndStartTimeLessThanOrderByStartTimeAsc(
            start, end);
    return ActivityMapper.mapToActivityResponseList(activities);
  }

  public Optional<Activity> getActivityByStrengthSessionExternalId(UUID strengthSessionExternalId) {
    return activityRepository.findByStrengthSessionExternalId(strengthSessionExternalId);
  }
}
