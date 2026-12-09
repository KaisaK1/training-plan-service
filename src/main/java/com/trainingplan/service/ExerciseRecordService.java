package com.trainingplan.service;

import com.trainingplan.dto.ExerciseMaxWeight;
import com.trainingplan.entity.SessionStatus;
import com.trainingplan.repository.StrengthSessionSetRepository;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ExerciseRecordService {
  private final StrengthSessionSetRepository strengthSessionSetRepository;

  public Map<UUID, BigDecimal> getMaxWeightsByExerciseId(List<UUID> exerciseExternalIds) {
    if (exerciseExternalIds.isEmpty()) {
      return Map.of();
    }

    return strengthSessionSetRepository
        .findMaxWeightsByExerciseIds(exerciseExternalIds, SessionStatus.COMPLETED)
        .stream()
        .collect(
            Collectors.toMap(ExerciseMaxWeight::exerciseExternalId, ExerciseMaxWeight::maxWeight));
  }
}
