package com.trainingplan.repository;

import com.trainingplan.entity.Race;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface RaceRepository extends JpaRepository<Race, String> {
  Optional<Race> findByExternalId(UUID externalId);
}
