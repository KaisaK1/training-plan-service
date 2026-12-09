package com.trainingplan.repository;

import com.trainingplan.entity.StrengthSessionExercise;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface StrengthSessionExerciseRepository
    extends JpaRepository<StrengthSessionExercise, Long> {
  Optional<StrengthSessionExercise> findBySessionExternalIdAndExerciseExternalId(
      UUID sessionExternalId, UUID exerciseExternalId);

  @Query(
      """
        SELECT DISTINCT se
        FROM StrengthSessionExercise se
        LEFT JOIN FETCH se.sets
        WHERE se.session.externalId = :externalId
      """)
  List<StrengthSessionExercise> findAllWithSetsBySessionExternalId(
      @Param("externalId") UUID externalId);
}
