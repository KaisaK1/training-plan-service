package com.trainingplan.service;

import com.trainingplan.dto.StrengthSessionSetResponse;
import com.trainingplan.dto.UpdateStrengthSetRequest;
import com.trainingplan.entity.*;
import com.trainingplan.exception.ResourceNotFoundException;
import com.trainingplan.mapper.StrengthSessionMapper;
import com.trainingplan.repository.StrengthSessionSetRepository;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class StrengthSessionSetService {
  private final StrengthSessionSetRepository strengthSessionSetRepository;
  private final StrengthSessionService strengthSessionService;
  private final StrengthSessionExerciseService strengthSessionExerciseService;

  @Transactional
  public StrengthSessionSetResponse updateSet(
      UUID setExternalId, UpdateStrengthSetRequest request) {

    StrengthSessionSet set = findSetByExternalId(setExternalId);
    validateSessionInProgress(set.getSessionExercise().getSession());

    if (request.weightKg() != null) {
      set.setWeightKg(request.weightKg());
    }

    if (request.reps() != null) {
      set.setReps(request.reps());
    }

    if (request.completed() != null) {
      set.setDone(request.completed());
      set.setCompletedAt(request.completed() ? Instant.now() : null);
    }

    set.setUpdatedAt(Instant.now());

    return StrengthSessionMapper.mapToStrengthSessionSetResponse(set);
  }

  @Transactional
  public StrengthSessionSetResponse addSet(UUID sessionExternalId, UUID exerciseExternalId) {

    StrengthSession session = strengthSessionService.getStrengthSession(sessionExternalId);
    validateSessionInProgress(session);

    StrengthSessionExercise sessionExercise =
        strengthSessionExerciseService.getStrengthSessionExercise(
            sessionExternalId, exerciseExternalId);

    List<StrengthSessionSet> sets =
        strengthSessionSetRepository.findAllBySessionExerciseIdOrderBySetNumber(
            sessionExercise.getId());

    StrengthSessionSet lastSet = sets.isEmpty() ? null : sets.getLast();

    StrengthSessionSet newSet =
        StrengthSessionMapper.mapToStrengthSessionSet(
            sessionExercise,
            sets.size() + 1,
            lastSet != null ? lastSet.getWeightKg() : BigDecimal.ZERO,
            lastSet != null ? lastSet.getReps() : 0);

    return StrengthSessionMapper.mapToStrengthSessionSetResponse(
        strengthSessionSetRepository.save(newSet));
  }

  @Transactional
  public void removeSet(UUID setExternalId) {

    StrengthSessionSet set = findSetByExternalId(setExternalId);

    validateSessionInProgress(set.getSessionExercise().getSession());

    strengthSessionSetRepository.delete(set);

    List<StrengthSessionSet> remainingSets =
        strengthSessionSetRepository.findAllBySessionExerciseIdOrderBySetNumber(
            set.getSessionExercise().getId());

    for (int i = 0; i < remainingSets.size(); i++) {
      StrengthSessionSet remainingSet = remainingSets.get(i);
      remainingSet.setSetNumber(i + 1);
    }

    strengthSessionSetRepository.saveAll(remainingSets);
  }

  private void validateSessionInProgress(StrengthSession session) {
    if (session.getStatus() != SessionStatus.IN_PROGRESS) {
      throw new IllegalStateException("Sets can only be modified while the session is in progress");
    }
  }

  private StrengthSessionSet findSetByExternalId(UUID setExternalId) {
    return strengthSessionSetRepository
        .findByExternalId(setExternalId)
        .orElseThrow(() -> new ResourceNotFoundException("Set not found: " + setExternalId));
  }
}
