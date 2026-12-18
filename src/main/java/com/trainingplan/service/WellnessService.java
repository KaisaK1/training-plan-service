package com.trainingplan.service;

import com.trainingplan.client.dto.GarminHrvResponse;
import com.trainingplan.client.dto.GarminWellnessResponse;
import com.trainingplan.dto.WellnessResponse;
import com.trainingplan.entity.DailyWellness;
import com.trainingplan.mapper.WellnessMapper;
import com.trainingplan.repository.DailyWellnessRepository;
import java.time.*;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class WellnessService {

  private final DailyWellnessRepository wellnessRepository;

  @Transactional
  public void saveOrUpdate(LocalDate date, GarminWellnessResponse wellness, GarminHrvResponse hrv) {
    DailyWellness existing = wellnessRepository.findByDate(date).orElseGet(DailyWellness::new);

    DailyWellness mapped = WellnessMapper.mapToDailyWellness(hrv, wellness);

    mapped.setId(existing.getId());

    if (existing.getId() != null) {
      mapped.setCreatedAt(existing.getCreatedAt());
    }

    mapped.setUpdatedAt(Instant.now());
    wellnessRepository.save(mapped);
  }

  public List<WellnessResponse> getWellnessData(LocalDate startDate, LocalDate endDate) {
    List<DailyWellness> wellnessData =
        wellnessRepository.findByDateBetweenOrderByDateAsc(startDate, endDate);
    return WellnessMapper.mapToWellnessResponseList(wellnessData);
  }
}
