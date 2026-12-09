package com.trainingplan.repository;

import com.trainingplan.entity.SessionStatus;
import com.trainingplan.entity.StrengthPlan;
import com.trainingplan.entity.StrengthSession;
import java.time.Instant;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface StrengthSessionRepository extends JpaRepository<StrengthSession, String> {
  Optional<StrengthSession> findByExternalId(UUID externalId);

  Optional<StrengthSession> findByPlanExternalIdAndStatus(
      UUID planExternalId, SessionStatus status);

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
}
