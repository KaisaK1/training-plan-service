package com.trainingplan.repository;

import com.trainingplan.entity.Exercise;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ExerciseRepository extends JpaRepository<Exercise, String> {
  List<Exercise> findAllByExternalIdIn(List<UUID> externalIds);

  Optional<Exercise> findByExternalId(UUID externalId);
}
