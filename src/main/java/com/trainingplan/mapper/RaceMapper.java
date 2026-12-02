package com.trainingplan.mapper;

import com.trainingplan.dto.RaceCreateRequest;
import com.trainingplan.dto.RaceResponse;
import com.trainingplan.entity.Race;
import com.trainingplan.entity.RaceStatus;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public class RaceMapper {
  public static RaceResponse mapToRaceResponse(Race race) {
    return RaceResponse.builder()
        .externalId(race.getExternalId())
        .name(race.getName())
        .date(race.getDate())
        .type(race.getType())
        .priority(race.getPriority())
        .status(race.getStatus())
        .distance(race.getDistance())
        .goalTime(race.getGoalTime())
        .location(race.getLocation())
        .notes(race.getNotes())
        .adaptTrainingPlan(race.isAdaptTrainingPlan())
        .build();
  }

  public static List<RaceResponse> mapToRaceResponseList(List<Race> races) {
    return races.stream().map(RaceMapper::mapToRaceResponse).toList();
  }

  public static Race mapToRace(RaceCreateRequest request) {
    return Race.builder()
        .externalId(UUID.randomUUID())
        .name(request.name())
        .date(request.date())
        .type(request.type())
        .priority(request.priority())
        .status(RaceStatus.PLANNED)
        .distance(request.distance())
        .goalTime(request.goalTime())
        .location(request.location())
        .notes(request.notes())
        .adaptTrainingPlan(request.adaptTrainingPlan())
        .createdAt(Instant.now())
        .build();
  }
}
