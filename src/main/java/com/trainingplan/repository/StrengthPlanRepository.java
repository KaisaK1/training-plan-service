package com.trainingplan.repository;

import com.trainingplan.entity.StrengthPlan;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

public interface StrengthPlanRepository extends JpaRepository<StrengthPlan, String> {
  @Query(
      """
        SELECT DISTINCT sp
        FROM StrengthPlan sp
        LEFT JOIN FETCH sp.exercises
        """)
  List<StrengthPlan> findAllWithExercises();

  Optional<StrengthPlan> findByExternalId(UUID externalId);
}
