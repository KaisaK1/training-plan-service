package com.trainingplan.service;

import com.trainingplan.dto.StrengthPlanExerciseRequest;
import com.trainingplan.dto.StrengthPlanRequest;
import com.trainingplan.dto.StrengthPlanResponse;
import com.trainingplan.entity.Exercise;
import com.trainingplan.entity.StrengthPlan;
import com.trainingplan.entity.StrengthPlanExercise;
import com.trainingplan.exception.ResourceNotFoundException;
import com.trainingplan.mapper.StrengthPlanMapper;
import com.trainingplan.repository.StrengthPlanRepository;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class StrengthPlanService {
  private final StrengthPlanRepository strengthPlanRepository;
  private final ExerciseService exerciseService;

  public List<StrengthPlanResponse> getStrengthPlans() {
    List<StrengthPlan> plans = strengthPlanRepository.findAllWithExercises();
    return StrengthPlanMapper.mapToPlanResponseList(plans);
  }

  public StrengthPlan getStrengthPlan(UUID planExternalId) {
    return strengthPlanRepository
        .findByExternalId(planExternalId)
        .orElseThrow(
            () -> new ResourceNotFoundException("Strength plan not found: " + planExternalId));
  }

  @Transactional
  public StrengthPlanResponse createStrengthPlan(StrengthPlanRequest request) {

    StrengthPlan plan = StrengthPlanMapper.mapToStrengthPlan(request);

    List<UUID> exerciseIds =
        request.exerciseRequests().stream()
            .map(StrengthPlanExerciseRequest::exerciseExternalId)
            .toList();

    List<Exercise> exercises = exerciseService.findExercisesByIds(exerciseIds);

    for (int i = 0; i < request.exerciseRequests().size(); i++) {
      StrengthPlanExerciseRequest exerciseRequest = request.exerciseRequests().get(i);

      Exercise exercise =
          exercises.stream()
              .filter(e -> e.getExternalId().equals(exerciseRequest.exerciseExternalId()))
              .findFirst()
              .orElseThrow();

      StrengthPlanExercise planExercise =
          StrengthPlanMapper.mapToStrengthPlanExercise(exerciseRequest);
      planExercise.setPosition(i);
      planExercise.setPlan(plan);
      planExercise.setExercise(exercise);

      plan.getExercises().add(planExercise);
    }

    return StrengthPlanMapper.mapToStrengthPlanResponse(strengthPlanRepository.save(plan));
  }

  @Transactional
  public StrengthPlanResponse deactivateStrengthPlan(UUID planExternalId) {
    StrengthPlan plan = getStrengthPlan(planExternalId);

    plan.setActive(false);

    return StrengthPlanMapper.mapToStrengthPlanResponse(plan);
  }
}
