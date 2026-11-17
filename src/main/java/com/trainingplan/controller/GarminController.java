package com.trainingplan.controller;

import com.trainingplan.service.GarminSyncService;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

@RestController
@Tag(name = "Garmin")
@RequestMapping("/api/garmin")
@RequiredArgsConstructor
public class GarminController {

    private final GarminSyncService garminSyncService;

    @PostMapping("/sync")
    public ResponseEntity<Void> syncGarminData(@RequestParam(required = false) LocalDate from) {
        if (from != null) {
            garminSyncService.syncDateRange(from);
        } else {
            garminSyncService.syncRecent();
        }
        return ResponseEntity.noContent().build();
    }
}


