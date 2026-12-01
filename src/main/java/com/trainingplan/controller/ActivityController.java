package com.trainingplan.controller;

import com.trainingplan.dto.ActivityResponse;
import com.trainingplan.dto.HistoricProgressResponse;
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
import java.time.LocalDateTime;
import java.util.List;

@RestController
@Tag(name = "Activity")
@RequestMapping("/api/activities")
@RequiredArgsConstructor
public class ActivityController {

    private final ActivityService activityService;

    @GetMapping("/weekly-summary/{weekStart}")
    public ResponseEntity<WeeklySummaryResponse> getActivitiesSummary(@PathVariable LocalDate weekStart) {
        return ResponseEntity.ok(activityService.getWeeklySummary(weekStart));
    }

    @GetMapping("/historic-progress")
    public ResponseEntity<List<HistoricProgressResponse>> getHistoricProgress() {
        return ResponseEntity.ok(activityService.getHistoricProgress());
    }

    @GetMapping("/start/{start}/end/{end}")
    public ResponseEntity<List<ActivityResponse>> getActivitiesForTimeRange(@PathVariable LocalDateTime start, @PathVariable LocalDateTime end) {
        return ResponseEntity.ok(activityService.getActivitiesForTimeRange(start, end));
    }
}


