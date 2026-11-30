package com.trainingplan.repository;

import com.trainingplan.entity.StrengthSessionSet;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface StrengthSessionSetRepository extends JpaRepository<StrengthSessionSet, Long> {
    Optional<StrengthSessionSet> findByExternalId(UUID externalId);
    List<StrengthSessionSet> findAllBySessionExerciseIdOrderBySetNumber(Long sessionExerciseId);
}
