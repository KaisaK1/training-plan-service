package com.trainingplan.controller;

import com.trainingplan.dto.StrengthPlanResponse;
import com.trainingplan.dto.StrengthSessionResponse;
import com.trainingplan.dto.StrengthSessionSetResponse;
import com.trainingplan.dto.UpdateStrengthSetRequest;
import com.trainingplan.service.StrengthPlanService;
import com.trainingplan.service.StrengthSessionService;
import com.trainingplan.service.StrengthSessionSetService;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@Tag(name = "Strength")
@RequestMapping("/api/strength")
@RequiredArgsConstructor
public class StrengthController {

    private final StrengthPlanService strengthPlanService;
    private final StrengthSessionService strengthSessionService;
    private final StrengthSessionSetService strengthSessionSetService;

    @GetMapping("/plans")
    public ResponseEntity<List<StrengthPlanResponse>> getStrengthPlans() {
        return ResponseEntity.ok(strengthPlanService.getStrengthPlans());
    }

    @GetMapping("/session/{sessionExternalId}")
    public ResponseEntity<StrengthSessionResponse> getStrengthSession(@PathVariable UUID sessionExternalId) {
        return ResponseEntity.ok(strengthSessionService.getStrengthSessionResponse(sessionExternalId));
    }

    @PostMapping("/session/{strengthPlanExternalId}/start")
    public ResponseEntity<StrengthSessionResponse> startStrengthSession(@PathVariable UUID strengthPlanExternalId) {
        return ResponseEntity.status(HttpStatus.CREATED).body(strengthSessionService.startSession(strengthPlanExternalId));
    }

    @PatchMapping("/session/{sessionExternalId}/finish")
    public ResponseEntity<StrengthSessionResponse> finishStrengthSession(@PathVariable UUID sessionExternalId) {
        return ResponseEntity.ok(strengthSessionService.finishSession(sessionExternalId));
    }

    @PatchMapping("/session/sets/{setExternalId}")
    public ResponseEntity<StrengthSessionSetResponse> updateSet(@PathVariable UUID setExternalId,
            @RequestBody UpdateStrengthSetRequest request) {
        return ResponseEntity.ok(strengthSessionSetService.updateSet(setExternalId, request));
    }

    @PostMapping("/session/{sessionExternalId}/exercises/{exerciseExternalId}/sets")
    public ResponseEntity<StrengthSessionSetResponse> addSet(
            @PathVariable UUID sessionExternalId,
            @PathVariable UUID exerciseExternalId) {
        return ResponseEntity.status(HttpStatus.CREATED).body(
                strengthSessionSetService.addSet(sessionExternalId, exerciseExternalId)
        );
    }

    @DeleteMapping("/session/sets/{setExternalId}")
    public ResponseEntity<Void> removeSet(@PathVariable UUID setExternalId) {
        strengthSessionSetService.removeSet(setExternalId);
        return ResponseEntity.noContent().build();
    }
}


