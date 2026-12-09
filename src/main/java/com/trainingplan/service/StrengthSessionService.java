package com.trainingplan.service;

import com.trainingplan.dto.StrengthSessionResponse;
import com.trainingplan.entity.*;
import com.trainingplan.exception.ResourceNotFoundException;
import com.trainingplan.mapper.StrengthSessionMapper;
import com.trainingplan.repository.StrengthSessionRepository;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Map;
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
  private final ExerciseService exerciseService;
  private final ExerciseRecordService exerciseRecordService;
  private final StrengthSessionExerciseService strengthSessionExerciseService;

  public StrengthSessionResponse getStrengthSessionResponse(UUID sessionExternalId) {
    StrengthSession session = getStrengthSession(sessionExternalId);
    return StrengthSessionMapper.mapToStrengthSessionResponse(session);
  }

  public StrengthSession getStrengthSession(UUID sessionExternalId) {
    StrengthSession session =
        strengthSessionRepository
            .findByExternalIdWithDetails(sessionExternalId)
            .orElseThrow(
                () ->
                    new ResourceNotFoundException(
                        "Strength session not found: " + sessionExternalId));

    strengthSessionExerciseService.findAllWithSetsBySessionExternalId(sessionExternalId);

    return session;
  }

  @Transactional
  public StrengthSessionResponse startSession(UUID strengthPlanExternalId) {
    Optional<StrengthSession> existingSession =
        strengthSessionRepository.findInProgressWithDetails(
            strengthPlanExternalId, SessionStatus.IN_PROGRESS);

    if (existingSession.isPresent()) {
      StrengthSession session = existingSession.get();

      strengthSessionExerciseService.findAllWithSetsBySessionExternalId(session.getExternalId());

      return StrengthSessionMapper.mapToStrengthSessionResponse(session);
    }

    StrengthPlan plan = strengthPlanService.getStrengthPlan(strengthPlanExternalId);

    if (plan.getExercises().isEmpty()) {
      throw new IllegalArgumentException("Cannot start a session with an empty plan");
    }

    Map<UUID, BigDecimal> personalRecords =
        exerciseRecordService.getMaxWeightsByExerciseId(
            plan.getExercises().stream()
                .map(planExercise -> planExercise.getExercise().getExternalId())
                .toList());

    StrengthSession session = StrengthSessionMapper.mapToStrengthSession(plan);

    for (StrengthPlanExercise planExercise : plan.getExercises()) {
      StrengthSessionExercise sessionExercise =
          StrengthSessionMapper.mapToStrengthSessionExercise(planExercise, session);

      BigDecimal startingWeight =
          personalRecords.getOrDefault(
              planExercise.getExercise().getExternalId(), planExercise.getTargetWeightKg());

      for (int setNumber = 1; setNumber <= planExercise.getTargetSets(); setNumber++) {
        StrengthSessionSet set =
            StrengthSessionMapper.mapToStrengthSessionSet(
                sessionExercise, setNumber, startingWeight, planExercise.getTargetReps());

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

  @Transactional
  public StrengthSessionResponse addExerciseToSession(
      UUID sessionExternalId, UUID exerciseExternalId) {
    StrengthSession session = getEditableSession(sessionExternalId);

    Exercise exercise = exerciseService.getExerciseByExternalId(exerciseExternalId);

    StrengthSessionExercise sessionExercise =
        StrengthSessionExercise.builder()
            .externalId(UUID.randomUUID())
            .session(session)
            .exercise(exercise)
            .position(
                session.getExercises().stream()
                        .mapToInt(StrengthSessionExercise::getPosition)
                        .max()
                        .orElse(-1)
                    + 1)
            .createdAt(Instant.now())
            .build();

    BigDecimal startingWeight =
        exerciseRecordService
            .getMaxWeightsByExerciseId(List.of(exercise.getExternalId()))
            .getOrDefault(exercise.getExternalId(), BigDecimal.ZERO);

    for (int setNumber = 1; setNumber <= 3; setNumber++) {
      sessionExercise
          .getSets()
          .add(
              StrengthSessionMapper.mapToStrengthSessionSet(
                  sessionExercise, setNumber, startingWeight, 10));
    }

    session.getExercises().add(sessionExercise);

    return StrengthSessionMapper.mapToStrengthSessionResponse(session);
  }

  @Transactional
  public StrengthSessionResponse removeExerciseFromSession(
      UUID sessionExternalId, UUID exerciseExternalId) {
    StrengthSession session = getEditableSession(sessionExternalId);

    StrengthSessionExercise sessionExercise =
        session.getExercises().stream()
            .filter(e -> e.getExercise().getExternalId().equals(exerciseExternalId))
            .findFirst()
            .orElseThrow(
                () ->
                    new ResourceNotFoundException(
                        "Exercise not found in session: " + exerciseExternalId));

    session.getExercises().remove(sessionExercise);

    for (int i = 0; i < session.getExercises().size(); i++) {
      session.getExercises().get(i).setPosition(i);
    }

    return StrengthSessionMapper.mapToStrengthSessionResponse(session);
  }

  private StrengthSession getEditableSession(UUID sessionExternalId) {
    StrengthSession session = getStrengthSession(sessionExternalId);

    if (session.getStatus() != SessionStatus.IN_PROGRESS) {
      throw new IllegalStateException("Only an in-progress session can be edited");
    }

    return session;
  }
}
