package com.trainingplan.repository;

import com.trainingplan.entity.StrengthPlan;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;

public interface StrengthPlanRepository extends JpaRepository<StrengthPlan, String> {
    @Query("""
        SELECT DISTINCT sp
        FROM StrengthPlan sp
        LEFT JOIN FETCH sp.exercises
        """)
    List<StrengthPlan> findAllWithExercises();
}
