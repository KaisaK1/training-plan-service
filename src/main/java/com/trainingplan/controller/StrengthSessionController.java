package com.trainingplan.controller;

import com.trainingplan.dto.*;
import com.trainingplan.service.StrengthSessionService;
import com.trainingplan.service.StrengthSessionSetService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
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

  @GetMapping("/{sessionExternalId}/details")
  public ResponseEntity<StrengthSessionResponse> getStrengthSessionWithDetails(
      @PathVariable UUID sessionExternalId) {
    return ResponseEntity.ok(
        strengthSessionService.getStrengthSessionDetailsResponse(sessionExternalId));
  }

  @GetMapping("/{strengthPlanExternalId}/recent")
  public ResponseEntity<List<StrengthSessionResponse>> getRecentSessions(
      @PathVariable UUID strengthPlanExternalId, @RequestParam(defaultValue = "5") int limit) {
    return ResponseEntity.ok(
        strengthSessionService.getRecentSessions(strengthPlanExternalId, limit));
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
      @PathVariable UUID setExternalId, @Valid @RequestBody StrengthSetUpdateRequest request) {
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
  public ResponseEntity<StrengthSessionResponse> removeExerciseFromSession(
      @PathVariable UUID sessionExternalId, @PathVariable UUID exerciseExternalId) {
    return ResponseEntity.ok(
        strengthSessionService.removeExerciseFromSession(sessionExternalId, exerciseExternalId));
  }

  @PutMapping("/{sessionExternalId}")
  public ResponseEntity<StrengthSessionResponse> updateNotes(
      @PathVariable UUID sessionExternalId,
      @Valid @RequestBody StrengthSessionUpdateRequest request) {
    return ResponseEntity.ok(
        strengthSessionService.updateNotes(sessionExternalId, request.notes()));
  }

  @DeleteMapping("/{sessionExternalId}")
  public ResponseEntity<Void> deleteSession(@PathVariable UUID sessionExternalId) {
    strengthSessionService.deleteSession(sessionExternalId);
    return ResponseEntity.noContent().build();
  }
}
