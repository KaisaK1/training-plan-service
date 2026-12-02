package com.trainingplan.controller;

import com.trainingplan.dto.StrengthPlanRequest;
import com.trainingplan.dto.StrengthPlanResponse;
import com.trainingplan.service.StrengthPlanService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import java.util.UUID;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@Tag(name = "Strength plan")
@RequestMapping("/api/strength-plans")
@RequiredArgsConstructor
public class StrengthPlanController {

  private final StrengthPlanService strengthPlanService;

  @GetMapping
  public ResponseEntity<List<StrengthPlanResponse>> getStrengthPlans() {
    return ResponseEntity.ok(strengthPlanService.getStrengthPlans());
  }

  @PostMapping
  public ResponseEntity<StrengthPlanResponse> createStrengthPlan(
      @Valid @RequestBody StrengthPlanRequest request) {
    return ResponseEntity.status(HttpStatus.CREATED)
        .body(strengthPlanService.createStrengthPlan(request));
  }

  @PatchMapping("/{planExternalId}/deactivate")
  public ResponseEntity<StrengthPlanResponse> deactivateStrengthPlan(
      @PathVariable UUID planExternalId) {
    return ResponseEntity.ok(strengthPlanService.deactivateStrengthPlan(planExternalId));
  }
}
