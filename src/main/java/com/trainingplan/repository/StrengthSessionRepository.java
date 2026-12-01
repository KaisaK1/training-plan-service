package com.trainingplan.repository;

import com.trainingplan.entity.SessionStatus;
import com.trainingplan.entity.StrengthSession;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface StrengthSessionRepository extends JpaRepository<StrengthSession, String> {
    Optional<StrengthSession> findByExternalId(UUID externalId);
    Optional<StrengthSession> findByPlanExternalIdAndStatus(UUID planExternalId, SessionStatus status);

    @Query("""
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
            LocalDateTime from,
            LocalDateTime to,
            SessionStatus status
    );
}
