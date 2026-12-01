package com.trainingplan.entity;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import lombok.experimental.SuperBuilder;
import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@Entity
@EqualsAndHashCode(callSuper = true)
@SuperBuilder
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "activities")
public class Activity extends BaseEntity {
    @Column(nullable = false, unique = true)
    private Long garminActivityId;

    @Column
    @Enumerated(value = EnumType.STRING)
    private ActivityType activityType;

    @Column
    private String name;

    @Column(nullable = false)
    private LocalDateTime startTime;

    @Column
    private LocalDateTime endTime;

    @Column(nullable = false, precision = 10, scale = 1)
    private BigDecimal duration;

    @Column(precision = 10, scale = 1)
    private BigDecimal movingTime;

    @Column
    private Double distance;

    @Column
    private Double elevationGain;

    @Column
    private Integer calories;

    @Column
    private Short avgHeartRate;

    @Column
    private Short maxHeartRate;

    @Column
    private Short avgPower;

    @Column
    private BigDecimal normPower;

    @Column
    private Short maxPower;

    @Column
    private BigDecimal avgSpeed;

    @JdbcTypeCode(SqlTypes.ARRAY)
    @Column(columnDefinition = "int[]")
    private Integer[] hrZoneSeconds;

    @JdbcTypeCode(SqlTypes.ARRAY)
    @Column(columnDefinition = "int[]")
    private Integer[] powerZoneSeconds;

    @Column
    private BigDecimal aerobicTe;

    @Column
    private BigDecimal anaerobicTe;

    @Column
    private String trainingEffectLabel;

    @Column
    private BigDecimal garminLoad;

    @Column
    private BigDecimal tss;

    @Column
    private BigDecimal intensityFactor;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "strength_session_id", unique = true)
    private StrengthSession strengthSession;
}
