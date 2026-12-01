package com.trainingplan.repository;

import com.trainingplan.entity.Activity;
import com.trainingplan.entity.ActivityType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

public interface ActivityRepository extends JpaRepository<Activity, Long> {
    Optional<Activity> findByGarminActivityId(Long garminActivityId);

    List<Activity> findByStartTimeGreaterThanEqualAndStartTimeLessThanOrderByStartTimeAsc(
            LocalDateTime start,
            LocalDateTime end
    );

    @Query("""
    SELECT a
    FROM Activity a
    WHERE a.activityType = :activityType
      AND a.startTime BETWEEN :from AND :to
      AND a.strengthSession IS NULL
    """)
    List<Activity> findUnmatchedStrengthActivities(
            LocalDateTime from,
            LocalDateTime to,
            ActivityType activityType
    );
}
