package com.trainingplan.controller;

import com.trainingplan.dto.StrengthSessionResponse;
import com.trainingplan.dto.StrengthSessionSetResponse;
import com.trainingplan.dto.UpdateStrengthSetRequest;
import com.trainingplan.service.StrengthSessionService;
import com.trainingplan.service.StrengthSessionSetService;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@Tag(name = "Strength session")
@RequestMapping("/api/strength-sessions")
@RequiredArgsConstructor
public class StrengthSessionController {

  private final StrengthSessionService strengthSessionService;
  private final StrengthSessionSetService strengthSessionSetService;

  @GetMapping("/{sessionExternalId}")
  public ResponseEntity<StrengthSessionResponse> getStrengthSession(
      @PathVariable UUID sessionExternalId) {
    return ResponseEntity.ok(strengthSessionService.getStrengthSessionResponse(sessionExternalId));
  }

  @PostMapping("/{strengthPlanExternalId}/start")
  public ResponseEntity<StrengthSessionResponse> startStrengthSession(
      @PathVariable UUID strengthPlanExternalId) {
    return ResponseEntity.status(HttpStatus.CREATED)
        .body(strengthSessionService.startSession(strengthPlanExternalId));
  }

  @PatchMapping("/{sessionExternalId}/finish")
  public ResponseEntity<StrengthSessionResponse> finishStrengthSession(
      @PathVariable UUID sessionExternalId) {
    return ResponseEntity.ok(strengthSessionService.finishSession(sessionExternalId));
  }

  @PatchMapping("/sets/{setExternalId}")
  public ResponseEntity<StrengthSessionSetResponse> updateSet(
      @PathVariable UUID setExternalId, @RequestBody UpdateStrengthSetRequest request) {
    return ResponseEntity.ok(strengthSessionSetService.updateSet(setExternalId, request));
  }

  @PostMapping("/{sessionExternalId}/exercises/{exerciseExternalId}/sets")
  public ResponseEntity<StrengthSessionSetResponse> addSet(
      @PathVariable UUID sessionExternalId, @PathVariable UUID exerciseExternalId) {
    return ResponseEntity.status(HttpStatus.CREATED)
        .body(strengthSessionSetService.addSet(sessionExternalId, exerciseExternalId));
  }

  @DeleteMapping("/sets/{setExternalId}")
  public ResponseEntity<Void> removeSet(@PathVariable UUID setExternalId) {
    strengthSessionSetService.removeSet(setExternalId);
    return ResponseEntity.noContent().build();
  }

  @PostMapping("/{sessionExternalId}/exercises/{exerciseExternalId}")
  public ResponseEntity<StrengthSessionResponse> addExerciseToSession(
      @PathVariable UUID sessionExternalId, @PathVariable UUID exerciseExternalId) {
    return ResponseEntity.ok(
        strengthSessionService.addExerciseToSession(sessionExternalId, exerciseExternalId));
  }

  @DeleteMapping("/{sessionExternalId}/exercises/{exerciseExternalId}")
  public StrengthSessionResponse removeExerciseFromSession(
      @PathVariable UUID sessionExternalId, @PathVariable UUID exerciseExternalId) {
    return strengthSessionService.removeExerciseFromSession(sessionExternalId, exerciseExternalId);
  }
}
