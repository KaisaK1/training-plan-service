package com.trainingplan.service;

import com.trainingplan.dto.StrengthSessionExerciseResponse;
import com.trainingplan.dto.StrengthSessionResponse;
import com.trainingplan.dto.WeightRecommendation;
import com.trainingplan.entity.*;
import com.trainingplan.exception.ResourceNotFoundException;
import com.trainingplan.mapper.StrengthSessionMapper;
import com.trainingplan.repository.StrengthSessionRepository;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class StrengthSessionService {
  private final StrengthSessionRepository strengthSessionRepository;
  private final StrengthPlanService strengthPlanService;
  private final ActivityMatchingService activityMatchingService;
  private final ExerciseService exerciseService;
  private final StrengthSessionExerciseService strengthSessionExerciseService;
  private final StrengthProgressionService strengthProgressionService;
  private final ActivityService activityService;

  public StrengthSessionResponse getStrengthSessionResponse(UUID sessionExternalId) {
    StrengthSession session = getStrengthSession(sessionExternalId);
    return StrengthSessionMapper.mapToStrengthSessionResponse(session);
  }

  public StrengthSessionResponse getStrengthSessionDetailsResponse(UUID sessionExternalId) {
    StrengthSession session = getStrengthSession(sessionExternalId);

    List<StrengthSession> previousSessions =
        strengthSessionRepository.findPreviousCompletedSession(
            session.getPlan().getExternalId(),
            session.getExternalId(),
            session.getStartedAt(),
            SessionStatus.COMPLETED,
            PageRequest.of(0, 1));

    Map<UUID, Map<Integer, StrengthSessionSet>> previousSets = new HashMap<>();
    List<StrengthSessionExerciseResponse> previousExercises = List.of();

    if (!previousSessions.isEmpty()) {
      StrengthSession previousSession = previousSessions.getFirst();

      previousExercises =
          StrengthSessionMapper.mapToExerciseResponseList(previousSession.getExercises());

      for (StrengthSessionExercise exercise : previousSession.getExercises()) {
        UUID exerciseExternalId = exercise.getExercise().getExternalId();

        Map<Integer, StrengthSessionSet> setsByNumber =
            exercise.getSets().stream()
                .filter(StrengthSessionSet::getDone)
                .collect(
                    Collectors.toMap(
                        StrengthSessionSet::getSetNumber,
                        Function.identity(),
                        (first, _) -> first));

        previousSets.put(exerciseExternalId, setsByNumber);
      }
    }

    return StrengthSessionMapper.mapToStrengthSessionResponse(
        session, previousSets, previousExercises);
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

    StrengthSession session = StrengthSessionMapper.mapToStrengthSession(plan);

    for (StrengthPlanExercise planExercise : plan.getExercises()) {
      StrengthSessionExercise sessionExercise =
          StrengthSessionMapper.mapToStrengthSessionExercise(planExercise, session);

      WeightRecommendation suggestion =
          strengthProgressionService.suggest(
              planExercise.getExercise().getExternalId(),
              planExercise.getTargetSets(),
              planExercise.getTargetReps(),
              planExercise.getTargetWeightKg());

      sessionExercise.setSuggestion(suggestion.type());
      sessionExercise.setPreviousWeightKg(suggestion.previousWeightKg());

      for (int setNumber = 1; setNumber <= planExercise.getTargetSets(); setNumber++) {
        sessionExercise
            .getSets()
            .add(
                StrengthSessionMapper.mapToStrengthSessionSet(
                    sessionExercise, setNumber, suggestion.weightKg(), suggestion.reps()));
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

    List<UUID> exerciseExternalIds =
        session.getExercises().stream()
            .map(se -> se.getExercise().getExternalId())
            .distinct()
            .toList();

    exerciseService.recalculatePrs(exerciseExternalIds);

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

    WeightRecommendation suggestion =
        strengthProgressionService.suggest(exerciseExternalId, 3, 10, BigDecimal.ZERO);

    for (int setNumber = 1; setNumber <= 3; setNumber++) {
      sessionExercise
          .getSets()
          .add(
              StrengthSessionMapper.mapToStrengthSessionSet(
                  sessionExercise, setNumber, suggestion.weightKg(), suggestion.reps()));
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

  public List<StrengthSessionResponse> getRecentSessions(UUID planExternalId, int limit) {
    Pageable pageable = PageRequest.of(0, limit, Sort.by(Sort.Direction.DESC, "startedAt"));

    var sessions =
        strengthSessionRepository.findCompletedSessionsWithExercisesAndSets(
            planExternalId, SessionStatus.COMPLETED, pageable);
    return StrengthSessionMapper.mapToStrengthSessionResponseList(sessions);
  }

  public StrengthSessionResponse updateNotes(UUID externalId, String notes) {
    StrengthSession session = getStrengthSession(externalId);
    session.setNotes(notes);
    strengthSessionRepository.save(session);
    return StrengthSessionMapper.mapToStrengthSessionResponse(session);
  }

  @Transactional
  public void deleteSession(UUID externalId) {
    StrengthSession session = getStrengthSession(externalId);

    activityService
        .getActivityByStrengthSessionExternalId(externalId)
        .ifPresent(activity -> activity.setStrengthSession(null));

    strengthSessionRepository.delete(session);
  }
}
