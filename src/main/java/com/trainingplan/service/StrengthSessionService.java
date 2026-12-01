package com.trainingplan.service;

import com.trainingplan.dto.StrengthSessionResponse;
import com.trainingplan.entity.*;
import com.trainingplan.exception.ResourceNotFoundException;
import com.trainingplan.mapper.StrengthSessionMapper;
import com.trainingplan.repository.StrengthSessionRepository;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class StrengthSessionService {
  private final StrengthSessionRepository strengthSessionRepository;
  private final StrengthPlanService strengthPlanService;
  private final ActivityMatchingService activityMatchingService;

  public StrengthSessionResponse getStrengthSessionResponse(UUID sessionExternalId) {
    StrengthSession session = getStrengthSession(sessionExternalId);
    return StrengthSessionMapper.mapToStrengthSessionResponse(session);
  }

  public StrengthSession getStrengthSession(UUID sessionExternalId) {
    return strengthSessionRepository
        .findByExternalId(sessionExternalId)
        .orElseThrow(
            () ->
                new ResourceNotFoundException("Strength session not found: " + sessionExternalId));
  }

  @Transactional
  public StrengthSessionResponse startSession(UUID strengthPlanExternalId) {
    StrengthPlan plan = strengthPlanService.getStrengthPlan(strengthPlanExternalId);

    if (plan.getExercises().isEmpty()) {
      throw new IllegalArgumentException("Cannot start a session with an empty plan");
    }

    Optional<StrengthSession> existingSession =
        strengthSessionRepository.findByPlanExternalIdAndStatus(
            strengthPlanExternalId, SessionStatus.IN_PROGRESS);

    if (existingSession.isPresent()) {
      return StrengthSessionMapper.mapToStrengthSessionResponse(existingSession.get());
    }

    StrengthSession session = StrengthSessionMapper.mapToStrengthSession(plan);

    for (StrengthPlanExercise planExercise : plan.getExercises()) {
      StrengthSessionExercise sessionExercise =
          StrengthSessionMapper.mapToStrengthSessionExercise(planExercise, session);

      for (int setNumber = 1; setNumber <= planExercise.getTargetSets(); setNumber++) {
        StrengthSessionSet set =
            StrengthSessionMapper.mapToStrengthSessionSet(
                sessionExercise,
                setNumber,
                planExercise.getTargetWeightKg(),
                planExercise.getTargetReps());

        sessionExercise.getSets().add(set);
      }

      session.getExercises().add(sessionExercise);
    }

    StrengthSession savedSession = strengthSessionRepository.save(session);

    return StrengthSessionMapper.mapToStrengthSessionResponse(savedSession);
  }

  @Transactional
  public StrengthSessionResponse finishSession(UUID sessionExternalId) {
    StrengthSession session = getStrengthSession(sessionExternalId);

    if (session.getStatus() != SessionStatus.IN_PROGRESS) {
      throw new IllegalStateException("Only an in-progress session can be finished");
    }

    session.setStatus(SessionStatus.COMPLETED);
    session.setEndedAt(Instant.now());

    activityMatchingService.match(session);

    return StrengthSessionMapper.mapToStrengthSessionResponse(session);
  }
}
