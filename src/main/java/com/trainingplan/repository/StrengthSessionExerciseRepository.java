package com.trainingplan.repository;

import com.trainingplan.entity.SessionStatus;
import com.trainingplan.entity.StrengthSessionExercise;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface StrengthSessionExerciseRepository
    extends JpaRepository<StrengthSessionExercise, Long> {
  Optional<StrengthSessionExercise> findBySessionExternalIdAndExerciseExternalId(
      UUID sessionExternalId, UUID exerciseExternalId);

  @Query(
      """
        SELECT DISTINCT se
        FROM StrengthSessionExercise se
        LEFT JOIN FETCH se.sets
        WHERE se.session.externalId = :externalId
      """)
  List<StrengthSessionExercise> findAllWithSetsBySessionExternalId(
      @Param("externalId") UUID externalId);

  @Query(
      """
        SELECT se FROM StrengthSessionExercise se
        JOIN se.session s
        WHERE se.exercise.externalId = :exerciseExternalId
          AND s.status = :status
        ORDER BY s.startedAt DESC
      """)
  List<StrengthSessionExercise> findRecentByExercise(
      @Param("exerciseExternalId") UUID exerciseExternalId, @Param("status") SessionStatus status);

  @Query(
      """
        SELECT previousExercise
        FROM StrengthSessionExercise previousExercise
        WHERE previousExercise.exercise.externalId = :exerciseExternalId
          AND previousExercise.session.externalId <> :currentSessionExternalId
          AND previousExercise.session.status = :status
          AND previousExercise.session.endedAt IS NOT NULL
          AND previousExercise.session.endedAt < :currentSessionStartedAt
          AND EXISTS (
              SELECT 1
              FROM StrengthSessionSet previousSet
              WHERE previousSet.sessionExercise = previousExercise
                AND previousSet.done = true
          )
        ORDER BY previousExercise.session.endedAt DESC
      """)
  List<StrengthSessionExercise> findPreviousCompletedExercise(
      @Param("exerciseExternalId") UUID exerciseExternalId,
      @Param("currentSessionExternalId") UUID currentSessionExternalId,
      @Param("currentSessionStartedAt") Instant currentSessionStartedAt,
      @Param("status") SessionStatus status,
      Pageable pageable);
}
