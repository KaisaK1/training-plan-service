package com.trainingplan.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

import com.trainingplan.dto.StrengthSessionResponse;
import com.trainingplan.entity.*;
import com.trainingplan.mapper.StrengthSessionMapper;
import com.trainingplan.repository.StrengthSessionRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class StrengthSessionService {
    private final StrengthSessionRepository strengthSessionRepository;
    private final StrengthPlanService strengthPlanService;

    public StrengthSessionResponse getStrengthSessionResponse(UUID sessionExternalId) {
        StrengthSession session = getStrengthSession(sessionExternalId);
        return StrengthSessionMapper.mapToStrengthSessionResponse(session);
    }

    public StrengthSession getStrengthSession(UUID sessionExternalId) {
        return strengthSessionRepository
                .findByExternalId(sessionExternalId)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Strength session not found: " + sessionExternalId
                ));
    }

    @Transactional
    public StrengthSessionResponse startSession(UUID strengthPlanExternalId) {
        StrengthPlan plan = strengthPlanService.getStrengthPlan(strengthPlanExternalId);

        if (plan.getExercises().isEmpty()) {
            throw new IllegalArgumentException(
                    "Cannot start a session with an empty plan"
            );
        }

        Optional<StrengthSession> existingSession =
                strengthSessionRepository.findByPlanExternalIdAndStatus(
                        strengthPlanExternalId,
                        SessionStatus.IN_PROGRESS
                );

        if (existingSession.isPresent()) {
            return StrengthSessionMapper.mapToStrengthSessionResponse(
                    existingSession.get()
            );
        }

        StrengthSession session = StrengthSession.builder()
                .externalId(UUID.randomUUID())
                .plan(plan)
                .startedAt(LocalDateTime.now())
                .status(SessionStatus.IN_PROGRESS)
                .createdAt(LocalDateTime.now())
                .build();

        for (StrengthPlanExercise planExercise : plan.getExercises()) {
            StrengthSessionExercise sessionExercise =
                    StrengthSessionExercise.builder()
                            .externalId(UUID.randomUUID())
                            .session(session)
                            .exercise(planExercise.getExercise())
                            .position(planExercise.getPosition())
                            .createdAt(LocalDateTime.now())
                            .build();

            for (int setNumber = 1; setNumber <= planExercise.getTargetSets(); setNumber++) {

                StrengthSessionSet set = StrengthSessionSet.builder()
                        .externalId(UUID.randomUUID())
                        .sessionExercise(sessionExercise)
                        .setNumber(setNumber)
                        .weightKg(
                        planExercise.getTargetWeightKg() != null
                                ? planExercise.getTargetWeightKg()
                                : BigDecimal.ZERO
                )
                        .reps(planExercise.getTargetReps())
                        .done(false)
                        .createdAt(LocalDateTime.now())
                        .build();

                sessionExercise.getSets().add(set);
            }

            session.getExercises().add(sessionExercise);
        }

        StrengthSession savedSession = strengthSessionRepository.save(session);

        return StrengthSessionMapper.mapToStrengthSessionResponse(savedSession);
    }

    @Transactional
    public StrengthSessionResponse finishSession(UUID sessionExternalId) {
        StrengthSession session = strengthSessionRepository
                .findByExternalId(sessionExternalId)
                .orElseThrow(() -> new EntityNotFoundException("Strength session not found"));

        if (!SessionStatus.IN_PROGRESS.equals(session.getStatus())) {
            throw new IllegalStateException(
                    "Only an in-progress session can be finished"
            );
        }

        session.setStatus(SessionStatus.COMPLETED);
        session.setEndedAt(LocalDateTime.now());

        StrengthSession savedSession = strengthSessionRepository.save(session);

        return StrengthSessionMapper.mapToStrengthSessionResponse(savedSession);
    }
}