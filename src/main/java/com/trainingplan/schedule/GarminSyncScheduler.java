package com.trainingplan.schedule;

import com.trainingplan.service.GarminSyncService;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class GarminSyncScheduler {

    private final GarminSyncService syncService;

    @Scheduled(fixedDelayString = "${sync.interval-ms:3600000}")
    public void syncGarminData() {
        syncService.syncRecent();
    }
}
