package com.trainingplan.repository;

import com.trainingplan.entity.Activity;
import com.trainingplan.entity.ActivityType;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface ActivityRepository extends JpaRepository<Activity, Long> {
  Optional<Activity> findByGarminActivityId(Long garminActivityId);

  List<Activity> findByStartTimeGreaterThanEqualAndStartTimeLessThanOrderByStartTimeAsc(
      Instant start, Instant end);

  @Query(
      """
    SELECT a
    FROM Activity a
    WHERE a.activityType = :activityType
      AND a.startTime BETWEEN :from AND :to
      AND a.strengthSession IS NULL
    """)
  List<Activity> findUnmatchedStrengthActivities(
      Instant from, Instant to, ActivityType activityType);

  Optional<Activity> findByStrengthSessionExternalId(UUID strengthSessionExternalId);
}
