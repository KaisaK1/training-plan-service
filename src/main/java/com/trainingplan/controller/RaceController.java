package com.trainingplan.controller;

import com.trainingplan.dto.RaceCreateRequest;
import com.trainingplan.dto.RaceResponse;
import com.trainingplan.dto.RaceUpdateRequest;
import com.trainingplan.service.RaceService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@Tag(name = "Race")
@RequestMapping("/api/races")
@RequiredArgsConstructor
public class RaceController {

  private final RaceService raceService;

  @GetMapping
  public ResponseEntity<List<RaceResponse>> getRaces() {
    return ResponseEntity.ok(raceService.getRaces());
  }

  @PostMapping
  public ResponseEntity<RaceResponse> createRace(
      @Valid @RequestBody RaceCreateRequest raceRequest) {
    return ResponseEntity.status(HttpStatus.CREATED).body(raceService.createRace(raceRequest));
  }

  @PutMapping("/{externalId}")
  public ResponseEntity<RaceResponse> updateRace(
      @PathVariable UUID externalId, @Valid @RequestBody RaceUpdateRequest request) {
    return ResponseEntity.ok(raceService.updateRace(externalId, request));
  }

  @DeleteMapping("/{externalId}")
  public ResponseEntity<Void> deleteRace(@PathVariable UUID externalId) {
    raceService.cancelRace(externalId);
    return ResponseEntity.noContent().build();
  }
}
