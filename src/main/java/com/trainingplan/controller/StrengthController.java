package com.trainingplan.controller;

import com.trainingplan.dto.StrengthPlanResponse;
import com.trainingplan.service.StrengthPlanService;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@Tag(name = "Strength")
@RequestMapping("/api/strength")
@RequiredArgsConstructor
public class StrengthController {

    private final StrengthPlanService strengthPlanService;

    @GetMapping("/plans")
    public ResponseEntity<List<StrengthPlanResponse>> getStrengthPlans() {
        return ResponseEntity.ok(strengthPlanService.getStrengthPlans());
    }
}


