package com.trainingplan.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;
import lombok.AllArgsConstructor;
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
@Table(name = "races")
public class Race extends BaseEntity {
  @Column(nullable = false)
  private UUID externalId;

  @Column(nullable = false)
  private String name;

  @Column(nullable = false)
  private LocalDate date;

  @Column(nullable = false)
  @Enumerated(value = EnumType.STRING)
  private ActivityType type;

  @Column(nullable = false)
  @Enumerated(value = EnumType.STRING)
  private Priority priority;

  @Column(nullable = false)
  @Enumerated(value = EnumType.STRING)
  private RaceStatus status;

  @Column(nullable = false, precision = 12, scale = 2)
  private BigDecimal distance;

  @Column private Integer goalTime;

  @Column private String location;

  @Column private String notes;

  @Column(nullable = false)
  private boolean adaptTrainingPlan;
}
