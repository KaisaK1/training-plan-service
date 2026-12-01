package com.trainingplan.controller;

import com.trainingplan.dto.StrengthPlanResponse;
import com.trainingplan.service.StrengthPlanService;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@Tag(name = "Strength")
@RequestMapping("/api/strength-plans")
@RequiredArgsConstructor
public class StrengthPlanController {

  private final StrengthPlanService strengthPlanService;

  @GetMapping
  public ResponseEntity<List<StrengthPlanResponse>> getStrengthPlans() {
    return ResponseEntity.ok(strengthPlanService.getStrengthPlans());
  }
}
