package com.trainingplan.service;

import com.trainingplan.dto.StrengthPlanResponse;
import com.trainingplan.entity.StrengthPlan;
import com.trainingplan.exception.ResourceNotFoundException;
import com.trainingplan.mapper.StrengthPlanMapper;
import com.trainingplan.repository.StrengthPlanRepository;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class StrengthPlanService {
  private final StrengthPlanRepository strengthPlanRepository;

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
}
