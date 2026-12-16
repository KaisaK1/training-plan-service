package com.trainingplan.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.util.Date;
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
@Table(name = "exercises")
public class Exercise extends BaseEntity {
  @Column(nullable = false)
  private UUID externalId;

  @Column(nullable = false)
  private String name;

  @Column private String muscleGroup;

  @Column private String equipment;

  @Column private String description;

  @Column(precision = 5, scale = 2)
  private BigDecimal prWeightKg;

  @Column private Integer prReps;

  @Column private Date prAchievedAt;
}
