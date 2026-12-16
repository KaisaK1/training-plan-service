package com.trainingplan.service;

import com.trainingplan.dto.ExerciseRequest;
import com.trainingplan.dto.ExerciseResponse;
import com.trainingplan.entity.Exercise;
import com.trainingplan.exception.ResourceNotFoundException;
import com.trainingplan.mapper.ExerciseMapper;
import com.trainingplan.repository.ExerciseRepository;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class ExerciseService {
  private final ExerciseRepository exerciseRepository;

  public ExerciseResponse createExercise(ExerciseRequest request) {

    Exercise exercise = ExerciseMapper.mapToExercise(request);
    return ExerciseMapper.mapToExerciseResponse(exerciseRepository.save(exercise));
  }

  public List<Exercise> findExercisesByIds(List<UUID> ids) {
    List<Exercise> exercises = exerciseRepository.findAllByExternalIdIn(ids);
    if (exercises.size() != ids.size()) {
      throw new ResourceNotFoundException("Some exercises were not found");
    }
    return exercises;
  }

  public Exercise getExerciseByExternalId(UUID externalId) {
    return exerciseRepository
        .findByExternalId(externalId)
        .orElseThrow(() -> new ResourceNotFoundException("Exercise not found: " + externalId));
  }

  public List<ExerciseResponse> getExercises() {
    return ExerciseMapper.mapToExerciseResponseList(exerciseRepository.findAll());
  }

  public void recalculatePrs(List<UUID> exerciseExternalIds) {
    exerciseRepository.recalculatePrs(exerciseExternalIds);
  }
}
