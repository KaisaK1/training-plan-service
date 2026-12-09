package com.trainingplan.repository;

import com.trainingplan.dto.ExerciseMaxWeight;
import com.trainingplan.entity.SessionStatus;
import com.trainingplan.entity.StrengthSessionSet;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface StrengthSessionSetRepository extends JpaRepository<StrengthSessionSet, Long> {
  Optional<StrengthSessionSet> findByExternalId(UUID externalId);

  List<StrengthSessionSet> findAllBySessionExerciseIdOrderBySetNumber(Long sessionExerciseId);

  @Query(
      """
        SELECT se.exercise.externalId AS exerciseExternalId, MAX(s.weightKg) AS maxWeight
        FROM StrengthSessionSet s
        JOIN s.sessionExercise se
        WHERE se.exercise.externalId IN :exerciseExternalIds
          AND s.done = true
          AND s.weightKg > 0
          AND se.session.status = :status
        GROUP BY se.exercise.externalId
        """)
  List<ExerciseMaxWeight> findMaxWeightsByExerciseIds(
      @Param("exerciseExternalIds") List<UUID> exerciseExternalIds,
      @Param("status") SessionStatus status);
}
