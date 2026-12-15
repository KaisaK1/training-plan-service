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
import java.time.Instant;
import java.util.*;
import java.util.function.Function;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class StrengthPlanService {
  private final StrengthPlanRepository strengthPlanRepository;
  private final ExerciseService exerciseService;
  private final StrengthSessionQueryService strengthSessionQueryService;

  public List<StrengthPlanResponse> getStrengthPlans() {
    List<StrengthPlan> plans = strengthPlanRepository.findAllWithExercises();
    Map<Long, UUID> activeByPlanId = strengthSessionQueryService.getActiveSessionIdsByPlanId(plans);

    return StrengthPlanMapper.mapToPlanResponseList(plans, activeByPlanId);
  }

  public StrengthPlanResponse getStrengthPlanResponse(UUID planExternalId) {
    var plan = getStrengthPlan(planExternalId);
    Map<Long, UUID> activeByPlanId =
        strengthSessionQueryService.getActiveSessionIdsByPlanId(List.of(plan));
    return StrengthPlanMapper.mapToStrengthPlanResponse(
        getStrengthPlan(planExternalId), activeByPlanId.get(plan.getId()));
  }

  public StrengthPlan getStrengthPlan(UUID planExternalId) {
    return strengthPlanRepository
        .findByExternalIdWithExercises(planExternalId)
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

    return StrengthPlanMapper.mapToStrengthPlanResponse(strengthPlanRepository.save(plan), null);
  }

  @Transactional
  public StrengthPlanResponse deactivateStrengthPlan(UUID planExternalId) {
    StrengthPlan plan = getStrengthPlan(planExternalId);

    plan.setActive(false);

    return StrengthPlanMapper.mapToStrengthPlanResponse(plan, null);
  }

  @Transactional
  public StrengthPlanResponse updateStrengthPlan(UUID externalId, StrengthPlanRequest request) {
    StrengthPlan plan = getStrengthPlan(externalId);

    plan.setName(request.name());
    plan.setDescription(request.description());

    Map<UUID, StrengthPlanExercise> existingExercises =
        plan.getExercises().stream()
            .collect(Collectors.toMap(StrengthPlanExercise::getExternalId, Function.identity()));

    Set<UUID> requestedExternalIds = new HashSet<>();

    List<StrengthPlanExercise> updatedExercises = new ArrayList<>();

    for (StrengthPlanExerciseRequest exerciseRequest : request.exerciseRequests()) {

      StrengthPlanExercise planExercise;

      if (exerciseRequest.externalId() != null) {

        UUID exerciseId = exerciseRequest.externalId();

        if (!requestedExternalIds.add(exerciseId)) {
          throw new IllegalArgumentException("Duplicate plan exercise: " + exerciseId);
        }

        planExercise = existingExercises.get(exerciseId);

        if (planExercise == null) {
          throw new IllegalArgumentException(
              "Exercise does not belong to this strength plan: " + exerciseId);
        }

      } else {
        planExercise =
            StrengthPlanExercise.builder()
                .externalId(UUID.randomUUID())
                .plan(plan)
                .createdAt(Instant.now())
                .build();
      }

      Exercise exercise =
          exerciseService.getExerciseByExternalId(exerciseRequest.exerciseExternalId());

      planExercise.setExercise(exercise);
      planExercise.setPosition(exerciseRequest.position());
      planExercise.setTargetSets(exerciseRequest.targetSets());
      planExercise.setTargetReps(exerciseRequest.targetReps());
      planExercise.setTargetWeightKg(exerciseRequest.targetWeightKg());

      updatedExercises.add(planExercise);
    }

    plan.getExercises().clear();
    plan.getExercises().addAll(updatedExercises);

    strengthPlanRepository.save(plan);

    return StrengthPlanMapper.mapToStrengthPlanResponse(plan, null);
  }
}
