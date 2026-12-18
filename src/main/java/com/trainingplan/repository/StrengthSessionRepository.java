package com.trainingplan.repository;

import com.trainingplan.entity.SessionStatus;
import com.trainingplan.entity.StrengthPlan;
import com.trainingplan.entity.StrengthSession;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface StrengthSessionRepository extends JpaRepository<StrengthSession, String> {
  @Query(
      """
        SELECT DISTINCT s
        FROM StrengthSession s
        LEFT JOIN FETCH s.plan
        LEFT JOIN FETCH s.activity
        LEFT JOIN FETCH s.exercises se
        LEFT JOIN FETCH se.exercise
        WHERE s.externalId = :externalId
      """)
  Optional<StrengthSession> findByExternalIdWithDetails(@Param("externalId") UUID externalId);

  @Query(
      """
        SELECT s
        FROM StrengthSession s
        WHERE s.status = :status
          AND s.startedAt BETWEEN :from AND :to
          AND NOT EXISTS (
              SELECT a.id
              FROM Activity a
              WHERE a.strengthSession = s
          )
      """)
  List<StrengthSession> findUnmatchedCompletedSessions(
      Instant from, Instant to, SessionStatus status);

  @Query(
      """
        SELECT s
        FROM StrengthSession s
        JOIN FETCH s.plan
        WHERE s.plan IN :plans
          AND s.status = :status
      """)
  List<StrengthSession> findByPlanInAndStatus(
      @Param("plans") List<StrengthPlan> plans, @Param("status") SessionStatus status);

  @Query(
      """
        SELECT DISTINCT s
        FROM StrengthSession s
        LEFT JOIN FETCH s.plan
        LEFT JOIN FETCH s.activity
        LEFT JOIN FETCH s.exercises se
        LEFT JOIN FETCH se.exercise
        WHERE s.plan.externalId = :planExternalId
          AND s.status = :status
      """)
  Optional<StrengthSession> findInProgressWithDetails(
      @Param("planExternalId") UUID planExternalId, @Param("status") SessionStatus status);

  @Query(
      """
        SELECT DISTINCT s
        FROM StrengthSession s
        LEFT JOIN FETCH s.exercises
        WHERE s.plan.externalId = :planExternalId
          AND s.status = :status
        ORDER BY s.startedAt DESC
      """)
  List<StrengthSession> findCompletedSessionsWithExercisesAndSets(
      @Param("planExternalId") UUID planExternalId,
      @Param("status") SessionStatus status,
      Pageable pageable);

  @Query(
      """
        SELECT previousSession
        FROM StrengthSession previousSession
        WHERE previousSession.plan.externalId = :planExternalId
          AND previousSession.externalId <> :currentSessionExternalId
          AND previousSession.status = :status
          AND previousSession.endedAt IS NOT NULL
          AND previousSession.endedAt < :currentSessionStartedAt
        ORDER BY previousSession.endedAt DESC
      """)
  List<StrengthSession> findPreviousCompletedSession(
      @Param("planExternalId") UUID planExternalId,
      @Param("currentSessionExternalId") UUID currentSessionExternalId,
      @Param("currentSessionStartedAt") Instant currentSessionStartedAt,
      @Param("status") SessionStatus status,
      Pageable pageable);
}
