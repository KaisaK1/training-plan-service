package com.trainingplan.repository;

import com.trainingplan.entity.DailyWellness;
import java.time.LocalDate;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface DailyWellnessRepository extends JpaRepository<DailyWellness, Long> {
  Optional<DailyWellness> findByDate(LocalDate date);
}
