package com.trainingplan.service;

import com.trainingplan.entity.SessionStatus;
import com.trainingplan.entity.StrengthPlan;
import com.trainingplan.entity.StrengthSession;
import com.trainingplan.repository.StrengthSessionRepository;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import java.util.stream.Collectors;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class StrengthSessionQueryService {

  private final StrengthSessionRepository strengthSessionRepository;

  public Map<Long, UUID> getActiveSessionIdsByPlanId(List<StrengthPlan> plans) {
    if (plans.isEmpty()) {
      return Map.of();
    }

    return strengthSessionRepository
        .findByPlanInAndStatus(plans, SessionStatus.IN_PROGRESS)
        .stream()
        .collect(Collectors.toMap(s -> s.getPlan().getId(), StrengthSession::getExternalId));
  }
}
