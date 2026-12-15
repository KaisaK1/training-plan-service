package com.trainingplan.service;

import com.trainingplan.entity.SessionStatus;
import com.trainingplan.entity.StrengthSession;
import com.trainingplan.entity.StrengthSessionExercise;
import com.trainingplan.exception.ResourceNotFoundException;
import com.trainingplan.repository.StrengthSessionExerciseRepository;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class StrengthSessionExerciseService {
  private final StrengthSessionExerciseRepository strengthSessionExerciseRepository;

  public StrengthSessionExercise getStrengthSessionExercise(
      UUID sessionExternalId, UUID exerciseExternalId) {
    return strengthSessionExerciseRepository
        .findBySessionExternalIdAndExerciseExternalId(sessionExternalId, exerciseExternalId)
        .orElseThrow(
            () ->
                new ResourceNotFoundException(
                    "Exercise '%s' not found in session '%s'"
                        .formatted(exerciseExternalId, sessionExternalId)));
  }

  public void findAllWithSetsBySessionExternalId(UUID sessionExternalId) {
    strengthSessionExerciseRepository.findAllWithSetsBySessionExternalId(sessionExternalId);
  }

  public List<StrengthSessionExercise> findRecentByExercise(
      UUID exerciseExternalId, SessionStatus status) {
    return strengthSessionExerciseRepository.findRecentByExercise(exerciseExternalId, status);
  }

  public List<StrengthSessionExercise> findPreviousCompletedExercise(
      UUID exerciseExternalId, StrengthSession session) {
    return strengthSessionExerciseRepository.findPreviousCompletedExercise(
        exerciseExternalId,
        session.getExternalId(),
        session.getStartedAt(),
        SessionStatus.COMPLETED,
        PageRequest.of(0, 1));
  }
}
