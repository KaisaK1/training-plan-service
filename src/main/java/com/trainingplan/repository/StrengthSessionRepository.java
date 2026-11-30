package com.trainingplan.repository;

import com.trainingplan.entity.SessionStatus;
import com.trainingplan.entity.StrengthSession;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface StrengthSessionRepository extends JpaRepository<StrengthSession, String> {
    Optional<StrengthSession> findByExternalId(UUID externalId);
    Optional<StrengthSession> findByPlanExternalIdAndStatus(UUID planExternalId, SessionStatus status);
}
