package com.trainingplan.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import lombok.*;
import lombok.experimental.SuperBuilder;

@Data
@Entity
@EqualsAndHashCode(callSuper = true)
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "strength_session_exercises")
public class StrengthSessionExercise extends BaseEntity {
  @Column(nullable = false)
  private UUID externalId;

  @Column(nullable = false)
  private Integer position;

  @Enumerated(EnumType.STRING)
  @Column
  private SuggestionType suggestion;

  @Column(precision = 5, scale = 2)
  private BigDecimal previousWeightKg;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  private StrengthSession session;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  private Exercise exercise;

  @Builder.Default
  @OneToMany(mappedBy = "sessionExercise", cascade = CascadeType.ALL, orphanRemoval = true)
  @OrderBy("setNumber ASC")
  private List<StrengthSessionSet> sets = new ArrayList<>();
}
