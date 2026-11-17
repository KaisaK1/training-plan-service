package com.trainingplan.repository;

import com.trainingplan.entity.DailyWellness;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.Optional;

public interface DailyWellnessRepository extends JpaRepository<DailyWellness, Long> {
    Optional<DailyWellness> findByDate(LocalDate date);
}
