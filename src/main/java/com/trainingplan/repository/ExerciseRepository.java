package com.trainingplan.repository;

import com.trainingplan.entity.Exercise;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface ExerciseRepository extends JpaRepository<Exercise, String> {
  List<Exercise> findAllByExternalIdIn(List<UUID> externalIds);

  Optional<Exercise> findByExternalId(UUID externalId);

  @Modifying(flushAutomatically = true, clearAutomatically = true)
  @Query(
      nativeQuery = true,
      value =
          """
            UPDATE exercises e
            SET (pr_weight_kg, pr_reps, pr_achieved_at) = (
                SELECT st.weight_kg, st.reps, COALESCE(st.completed_at, s.started_at)
                FROM strength_sets st
                    JOIN strength_session_exercises se ON se.id = st.session_exercise_id
                    JOIN strength_sessions s ON s.id = se.session_id
                WHERE se.exercise_id = e.id
                    AND s.status = 'COMPLETED'
                    AND st.done
                    AND st.reps > 0
                ORDER BY st.weight_kg DESC, st.reps DESC, COALESCE(st.completed_at, s.started_at)
                LIMIT 1
            ),
            updated_at = now()
            WHERE e.external_id IN (:exerciseExternalIds)
          """)
  void recalculatePrs(@Param("exerciseExternalIds") List<UUID> exerciseExternalIds);
}
