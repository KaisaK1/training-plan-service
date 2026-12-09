package com.trainingplan.repository;

import com.trainingplan.entity.StrengthPlan;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface StrengthPlanRepository extends JpaRepository<StrengthPlan, String> {
  @Query(
      """
        SELECT DISTINCT sp
        FROM StrengthPlan sp
        LEFT JOIN FETCH sp.exercises spe
        LEFT JOIN FETCH spe.exercise
      """)
  List<StrengthPlan> findAllWithExercises();

  @Query(
      """
        SELECT DISTINCT sp
        FROM StrengthPlan sp
        LEFT JOIN FETCH sp.exercises spe
        LEFT JOIN FETCH spe.exercise
        WHERE sp.externalId = :externalId
      """)
  Optional<StrengthPlan> findByExternalIdWithExercises(@Param("externalId") UUID externalId);
}
