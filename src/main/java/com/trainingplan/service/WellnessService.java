package com.trainingplan.service;

import java.time.*;
import com.trainingplan.client.dto.GarminHrvResponse;
import com.trainingplan.client.dto.GarminWellnessResponse;
import com.trainingplan.entity.DailyWellness;
import com.trainingplan.mapper.WellnessMapper;
import com.trainingplan.repository.DailyWellnessRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class WellnessService {

    private final DailyWellnessRepository wellnessRepository;

    @Transactional
    public void saveOrUpdate(
            LocalDate date,
            GarminWellnessResponse wellness,
            GarminHrvResponse hrv
    ) {
        DailyWellness existing = wellnessRepository.findByDate(date)
                .orElseGet(DailyWellness::new);

        DailyWellness mapped = WellnessMapper.mapToDailyWellness(hrv, wellness);

        mapped.setId(existing.getId());

        if (existing.getId() != null) {
            mapped.setCreatedAt(existing.getCreatedAt());
        }

        mapped.setUpdatedAt(LocalDateTime.now());
        wellnessRepository.save(mapped);
    }
}