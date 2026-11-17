package com.trainingplan.controller;

import com.trainingplan.dto.WeeklySummaryResponse;
import com.trainingplan.service.ActivityService;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

@RestController
@Tag(name = "Activities")
@RequestMapping("/api/activities")
@RequiredArgsConstructor
public class ActivitiesController {

    private final ActivityService activityService;

    @GetMapping("/weekly-summary/{weekStart}")
    public ResponseEntity<WeeklySummaryResponse> getActivitiesSummary(@PathVariable LocalDate weekStart) {
        return ResponseEntity.ok(activityService.getWeeklySummary(weekStart));
    }
}


