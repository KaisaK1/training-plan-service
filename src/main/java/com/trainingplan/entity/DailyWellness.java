package com.trainingplan.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@Entity
@EqualsAndHashCode(callSuper = true)
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "daily_wellness")
public class DailyWellness extends BaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private LocalDate date;

    @Column
    private Short restingHr;

    @Column
    private BigDecimal hrvOvernightAvg;

    @Column
    private String hrvStatus;

    @Column
    private Integer sleepSeconds;

    @Column
    private Short bodyBatteryHigh;

    @Column
    private Short bodyBatteryLow;

    @Column
    private Short stressAvg;

    @Column
    private Integer steps;
}
