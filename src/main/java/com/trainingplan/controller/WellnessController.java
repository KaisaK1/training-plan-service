package com.trainingplan.controller;

import com.trainingplan.dto.WellnessResponse;
import com.trainingplan.service.WellnessService;
import io.swagger.v3.oas.annotations.tags.Tag;
import java.time.LocalDate;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@Tag(name = "Wellness")
@RequestMapping("/api/wellness")
@RequiredArgsConstructor
public class WellnessController {

  private final WellnessService wellnessService;

  @GetMapping("/start/{startDate}/end/{endDate}")
  public ResponseEntity<List<WellnessResponse>> getWellnessData(
      @PathVariable LocalDate startDate, @PathVariable LocalDate endDate) {
    return ResponseEntity.ok(wellnessService.getWellnessData(startDate, endDate));
  }
}
