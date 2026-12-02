package com.trainingplan.service;

import com.trainingplan.dto.RaceCreateRequest;
import com.trainingplan.dto.RaceResponse;
import com.trainingplan.dto.RaceUpdateRequest;
import com.trainingplan.entity.Race;
import com.trainingplan.entity.RaceStatus;
import com.trainingplan.exception.ResourceNotFoundException;
import com.trainingplan.mapper.RaceMapper;
import com.trainingplan.repository.RaceRepository;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class RaceService {
  private final RaceRepository raceRepository;

  public List<RaceResponse> getRaces() {
    List<Race> races = raceRepository.findAll();
    return RaceMapper.mapToRaceResponseList(races);
  }

  public RaceResponse createRace(RaceCreateRequest request) {
    Race race = RaceMapper.mapToRace(request);

    Race savedRace = raceRepository.save(race);

    return RaceMapper.mapToRaceResponse(savedRace);
  }

  public void cancelRace(UUID externalId) {
    Race race = findRaceByExternalId(externalId);

    race.setStatus(RaceStatus.CANCELED);
    raceRepository.save(race);
  }

  public RaceResponse updateRace(UUID externalId, RaceUpdateRequest request) {
    Race race = findRaceByExternalId(externalId);

    if (race.getStatus() == RaceStatus.CANCELED) {
      throw new IllegalStateException("Cannot update a cancelled race");
    }

    race.setName(request.name() != null ? request.name() : race.getName());
    race.setDate(request.date() != null ? request.date() : race.getDate());
    race.setPriority(request.priority() != null ? request.priority() : race.getPriority());
    race.setDistance(request.distance() != null ? request.distance() : race.getDistance());
    race.setGoalTime(request.goalTime() != null ? request.goalTime() : race.getGoalTime());
    race.setLocation(request.location() != null ? request.location() : race.getLocation());
    race.setNotes(request.notes() != null ? request.notes() : race.getNotes());
    race.setAdaptTrainingPlan(
        request.adaptTrainingPlan() != null
            ? request.adaptTrainingPlan()
            : race.isAdaptTrainingPlan());

    Race updatedRace = raceRepository.save(race);

    return RaceMapper.mapToRaceResponse(updatedRace);
  }

  private Race findRaceByExternalId(UUID externalId) {
    return raceRepository
        .findByExternalId(externalId)
        .orElseThrow(() -> new ResourceNotFoundException("Race not found: " + externalId));
  }
}
