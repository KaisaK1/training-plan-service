package com.trainingplan.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import com.trainingplan.dto.StrengthSessionSetResponse;
import com.trainingplan.dto.UpdateStrengthSetRequest;
import com.trainingplan.entity.*;
import com.trainingplan.mapper.StrengthSessionMapper;
import com.trainingplan.repository.StrengthSessionSetRepository;
import jakarta.persistence.EntityNotFoundException;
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
    public StrengthSessionSetResponse updateSet(UUID setExternalId, UpdateStrengthSetRequest request) {

        StrengthSessionSet set = strengthSessionSetRepository.findByExternalId(setExternalId)
                .orElseThrow(() -> new EntityNotFoundException("Set not found"));

        validateSessionInProgress(set.getSessionExercise().getSession());

        if (request.weightKg() != null) {
            set.setWeightKg(request.weightKg());
        }

        if (request.reps() != null) {
            set.setReps(request.reps());
        }

        if (request.completed() != null) {
            set.setDone(request.completed());
            set.setCompletedAt(request.completed()
                    ? LocalDateTime.now()
                    : null);
        }

        set.setUpdatedAt(LocalDateTime.now());

        return StrengthSessionMapper.mapToStrengthSessionSetResponse(strengthSessionSetRepository.save(set)
        );
    }

    @Transactional
    public StrengthSessionSetResponse addSet(UUID sessionExternalId, UUID exerciseExternalId) {

        StrengthSession session = strengthSessionService.getStrengthSession(sessionExternalId);

        validateSessionInProgress(session);

        StrengthSessionExercise sessionExercise = strengthSessionExerciseService
                .getStrengthSessionExercise(sessionExternalId, exerciseExternalId);

        List<StrengthSessionSet> sets = strengthSessionSetRepository
                .findAllBySessionExerciseIdOrderBySetNumber(sessionExercise.getId());

        StrengthSessionSet lastSet = sets.isEmpty() ? null : sets.getLast();

        StrengthSessionSet newSet = new StrengthSessionSet();
        newSet.setSessionExercise(sessionExercise);
        newSet.setSetNumber(sets.size() + 1);
        newSet.setWeightKg(lastSet != null ? lastSet.getWeightKg() : BigDecimal.ZERO);
        newSet.setReps(lastSet != null ? lastSet.getReps() : 0);
        newSet.setDone(false);
        newSet.setCompletedAt(null);
        newSet.setCreatedAt(LocalDateTime.now());
        newSet.setExternalId(UUID.randomUUID());

        return StrengthSessionMapper.mapToStrengthSessionSetResponse(strengthSessionSetRepository.save(newSet));
    }

    @Transactional
    public void removeSet(UUID setExternalId) {

        StrengthSessionSet set = strengthSessionSetRepository.findByExternalId(setExternalId)
                .orElseThrow(() -> new EntityNotFoundException("Set not found"));

        validateSessionInProgress(set.getSessionExercise().getSession());

        Long sessionExerciseId = set.getSessionExercise().getId();

        strengthSessionSetRepository.delete(set);

        List<StrengthSessionSet> remainingSets =
                strengthSessionSetRepository.findAllBySessionExerciseIdOrderBySetNumber(
                        sessionExerciseId);

        for (int i = 0; i < remainingSets.size(); i++) {
            StrengthSessionSet remainingSet = remainingSets.get(i);
            remainingSet.setSetNumber(i + 1);
        }

        strengthSessionSetRepository.saveAll(remainingSets);
    }

    private void validateSessionInProgress(StrengthSession session) {
        if (!SessionStatus.IN_PROGRESS.equals(session.getStatus())) {
            throw new IllegalStateException("Sets can only be modified while the session is in progress");
        }
    }
}
