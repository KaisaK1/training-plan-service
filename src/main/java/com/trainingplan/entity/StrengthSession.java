package com.trainingplan.entity;

import jakarta.persistence.*;
import java.time.Instant;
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
@Table(name = "strength_sessions")
public class StrengthSession extends BaseEntity {
  @Column(nullable = false)
  private UUID externalId;

  @Column(nullable = false)
  private Instant startedAt;

  @Column private Instant endedAt;

  @Enumerated(EnumType.STRING)
  @Column(nullable = false)
  private SessionStatus status;

  @ManyToOne(fetch = FetchType.LAZY, optional = false)
  private StrengthPlan plan;

  @Builder.Default
  @OneToMany(mappedBy = "session", cascade = CascadeType.ALL, orphanRemoval = true)
  private List<StrengthSessionExercise> exercises = new ArrayList<>();

  @OneToOne(mappedBy = "strengthSession")
  private Activity activity;

  @Column private String notes;
}
