package com.trainingplan.entity;

import jakarta.persistence.*;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

@Data
@Entity
@EqualsAndHashCode(callSuper = true)
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "strength_plans")
public class StrengthPlan extends BaseEntity {
  @Column(nullable = false)
  private UUID externalId;

  @Column(nullable = false)
  private String name;

  @Builder.Default
  @Column(nullable = false)
  private Boolean active = true;

  @Column private String description;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false)
  private PlanSource source;

  @Builder.Default
  @OneToMany(mappedBy = "plan", cascade = CascadeType.ALL, orphanRemoval = true)
  @OrderBy("position ASC")
  private List<StrengthPlanExercise> exercises = new ArrayList<>();
}
