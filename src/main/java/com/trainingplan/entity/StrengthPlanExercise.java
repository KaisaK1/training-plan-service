package com.trainingplan.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.math.BigDecimal;
import java.util.UUID;

@Data
@Entity
@EqualsAndHashCode(callSuper = true)
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "strength_plan_exercises")
public class StrengthPlanExercise extends BaseEntity {
    @Column(nullable = false)
    private UUID externalId;

    @Column
    private Integer position;

    @Column(nullable = false)
    private Integer targetSets;

    @Column(nullable = false)
    private Integer targetReps;

    @Column(precision = 5, scale = 2)
    private BigDecimal targetWeightKg;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private StrengthPlan plan;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private Exercise exercise;
}
