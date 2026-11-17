package com.trainingplan.service;

import com.trainingplan.client.GarminClient;
import com.trainingplan.client.dto.GarminActivityResponse;
import com.trainingplan.client.dto.GarminHrvResponse;
import com.trainingplan.client.dto.GarminWellnessResponse;
import com.trainingplan.entity.SyncState;
import com.trainingplan.repository.SyncStateRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;

@Slf4j
@Service
@RequiredArgsConstructor
public class GarminSyncService {

    private static final int LOOKBACK_DAYS = 5;
    private static final String ACTIVITIES = "ACTIVITIES";

    private final GarminClient garminClient;
    private final SyncStateRepository syncStateRepository;
    private final ActivityService activityService;
    private final WellnessService wellnessService;

    public void syncRecent() {
        LocalDate today = LocalDate.now(ZoneId.of("Europe/Tallinn"));
        LocalDate from = today.minusDays(LOOKBACK_DAYS);

        syncDateRange(from);
    }

    public void syncDateRange(LocalDate startDate) {
        LocalDate endDate = LocalDate.now(ZoneId.of("Europe/Tallinn"));

        if (startDate.isAfter(endDate)) {
            throw new IllegalArgumentException("Start date cannot be in the future");
        }

        SyncState state = syncStateRepository.findById(ACTIVITIES)
                .orElseGet(() -> new SyncState(ACTIVITIES, null, null, null));

        state.setLastAttemptAt(Instant.now());
        state.setLastError(null);
        syncStateRepository.save(state);

        try {
            syncActivities(startDate, endDate);
            syncWellness(startDate, endDate);

            state.setLastSuccessfulSyncAt(Instant.now());

            log.info("Garmin sync completed successfully: {} - {}", startDate, endDate);

        } catch (Exception e) {
            state.setLastError(e.getMessage());
            log.error("Garmin synchronization failed", e);
            throw e;

        } finally {
            syncStateRepository.save(state);
        }
    }

    private void syncActivities(LocalDate from, LocalDate to) {
        List<GarminActivityResponse> activities = garminClient.getActivities(from, to);

        for (GarminActivityResponse activity : activities) {
            activityService.saveOrUpdate(activity);
        }

        log.info("Processed {} Garmin activities", activities.size());
    }

    public void syncWellness(LocalDate from, LocalDate to) {

        for (LocalDate date = from;
             !date.isAfter(to);
             date = date.plusDays(1)) {

            try {
                GarminWellnessResponse wellness = garminClient.getWellnessData(date);
                GarminHrvResponse hrv = garminClient.getHrvData(date);

                wellnessService.saveOrUpdate(date, wellness, hrv);

            } catch (Exception e) {
                log.error("Failed to sync wellness for {}", date, e);
            }
        }
    }
}
