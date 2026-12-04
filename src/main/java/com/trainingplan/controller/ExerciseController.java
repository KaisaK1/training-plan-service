package com.trainingplan.controller;

import com.trainingplan.dto.ExerciseRequest;
import com.trainingplan.dto.ExerciseResponse;
import com.trainingplan.service.ExerciseService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@Tag(name = "Exercise")
@RequestMapping("/api/exercises")
@RequiredArgsConstructor
public class ExerciseController {

  private final ExerciseService exerciseService;

  @PostMapping
  public ResponseEntity<ExerciseResponse> createExercise(
      @Valid @RequestBody ExerciseRequest request) {
    return ResponseEntity.status(HttpStatus.CREATED).body(exerciseService.createExercise(request));
  }

  @GetMapping
  public ResponseEntity<List<ExerciseResponse>> getExercises() {
    return ResponseEntity.ok(exerciseService.getExercises());
  }
}
