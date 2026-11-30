package com.trainingplan.service;

import java.util.UUID;

import com.trainingplan.entity.StrengthSessionExercise;
import com.trainingplan.repository.StrengthSessionExerciseRepository;
import jakarta.persistence.EntityNotFoundException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class StrengthSessionExerciseService {
    private final StrengthSessionExerciseRepository strengthSessionExerciseRepository;

    public StrengthSessionExercise getStrengthSessionExercise(UUID sessionExternalId, UUID exerciseExternalId) {
        return strengthSessionExerciseRepository.findBySessionExternalIdAndExerciseExternalId(
                        sessionExternalId, exerciseExternalId)
                .orElseThrow(() -> new EntityNotFoundException("Exercise not found in session"));
    }
}