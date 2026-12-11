package com.trainingplan.service;

import com.trainingplan.dto.Equipment;
import com.trainingplan.dto.WeightRecommendation;
import com.trainingplan.entity.SessionStatus;
import com.trainingplan.entity.StrengthSessionExercise;
import com.trainingplan.entity.StrengthSessionSet;
import com.trainingplan.entity.SuggestionType;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class StrengthProgressionService {
  private final StrengthSessionExerciseService sessionExerciseService;

  private static final BigDecimal DEFAULT_STEP = new BigDecimal("2.50");
  private static final BigDecimal DELOAD_FACTOR = new BigDecimal("0.95");
  private static final double FAIL_REP_RATIO = 0.8;
  private static final double REP_RANGE_FACTOR = 1.2;

  private enum Outcome {
    SUCCESS,
    HOLD,
    FAIL
  }

  public WeightRecommendation suggest(
      UUID exerciseExternalId, int targetSets, int targetReps, BigDecimal fallbackWeight) {

    BigDecimal fallback = fallbackWeight != null ? fallbackWeight : BigDecimal.ZERO;
    int repsMax = repsMaxFor(targetReps);

    List<StrengthSessionExercise> history =
        sessionExerciseService
            .findRecentByExercise(exerciseExternalId, SessionStatus.COMPLETED)
            .stream()
            .filter(se -> se.getSets().stream().anyMatch(StrengthSessionSet::getDone))
            .limit(2)
            .toList();

    if (history.isEmpty()) {
      return new WeightRecommendation(fallback, null, targetReps, SuggestionType.NO_HISTORY);
    }

    StrengthSessionExercise last = history.getFirst();
    BigDecimal step =
        stepFor(
            last.getExercise().getEquipment() != null
                ? Equipment.valueOf(last.getExercise().getEquipment())
                : null);
    BigDecimal lastWeight = workingWeight(last);
    Outcome lastOutcome = evaluate(last, targetSets, targetReps, repsMax);

    // Bodyweight exercises: progress by reps only
    if (lastWeight.signum() == 0) {
      return new WeightRecommendation(
          lastWeight, lastWeight, nextReps(last, targetReps, repsMax), SuggestionType.MAINTAIN);
    }

    boolean previousSessionSuccessful =
        history.size() >= 2
            && workingWeight(history.get(1)).compareTo(lastWeight) == 0
            && evaluate(history.get(1), targetSets, targetReps, repsMax) == Outcome.SUCCESS;

    // INCREASE: every set reached the top of the range
    if (lastOutcome == Outcome.SUCCESS && previousSessionSuccessful) {
      return new WeightRecommendation(
          lastWeight.add(step), lastWeight, targetReps, SuggestionType.INCREASE);
    }

    // DECREASE: two clear failures in a row
    boolean failedTwice =
        lastOutcome == Outcome.FAIL
            && history.size() >= 2
            && workingWeight(history.get(1)).compareTo(lastWeight) == 0
            && evaluate(history.get(1), targetSets, targetReps, repsMax) == Outcome.FAIL;

    if (failedTwice) {
      BigDecimal lowered = roundToStep(lastWeight.multiply(DELOAD_FACTOR), step);
      if (lowered.compareTo(lastWeight) >= 0) {
        lowered = lastWeight.subtract(step);
      }
      return new WeightRecommendation(
          lowered.max(BigDecimal.ZERO), lastWeight, targetReps, SuggestionType.DECREASE);
    }

    // MAINTAIN: same weight, try to beat last session's weakest set
    return new WeightRecommendation(
        lastWeight, lastWeight, nextReps(last, targetReps, repsMax), SuggestionType.MAINTAIN);
  }

  private int repsMaxFor(int targetReps) {
    return Math.max(targetReps + 1, (int) Math.round(targetReps * REP_RANGE_FACTOR));
  }

  private Outcome evaluate(StrengthSessionExercise se, int targetSets, int repsMin, int repsMax) {
    List<StrengthSessionSet> done =
        se.getSets().stream().filter(StrengthSessionSet::getDone).toList();

    if (done.size() >= targetSets && done.stream().allMatch(s -> s.getReps() >= repsMax)) {
      return Outcome.SUCCESS;
    }

    double avgReps = done.stream().mapToInt(StrengthSessionSet::getReps).average().orElse(0);
    boolean tooFewSets = done.size() < Math.ceil(targetSets / 2.0);

    if (tooFewSets || avgReps < repsMin * FAIL_REP_RATIO) {
      return Outcome.FAIL;
    }
    return Outcome.HOLD;
  }

  private int nextReps(StrengthSessionExercise se, int targetReps, int repsMax) {

    List<StrengthSessionSet> done =
        se.getSets().stream().filter(StrengthSessionSet::getDone).toList();

    if (done.isEmpty()) {
      return targetReps;
    }

    int weakest = done.stream().mapToInt(StrengthSessionSet::getReps).min().orElse(targetReps);

    // If the weakest set hasn't reached the configured target, keep working toward that target.
    if (weakest < targetReps) {
      return targetReps;
    }

    return Math.min(repsMax, weakest + 1);
  }

  private BigDecimal workingWeight(StrengthSessionExercise se) {
    return se.getSets().stream()
        .filter(StrengthSessionSet::getDone)
        .map(StrengthSessionSet::getWeightKg)
        .max(Comparator.naturalOrder())
        .orElse(BigDecimal.ZERO);
  }

  private BigDecimal stepFor(Equipment equipment) {
    if (equipment == null) {
      return DEFAULT_STEP;
    }

    return switch (equipment) {
      case BARBELL, CABLE, SMITH_MACHINE -> new BigDecimal("2.50");

      case DUMBBELL, MEDICINE_BALL -> new BigDecimal("1.00");

      case MACHINE -> new BigDecimal("5.00");

      case KETTLEBELL -> new BigDecimal("2.00");

      case BODYWEIGHT -> BigDecimal.ZERO;

      case OTHER -> DEFAULT_STEP;
    };
  }

  private BigDecimal roundToStep(BigDecimal value, BigDecimal step) {
    return value.divide(step, 0, RoundingMode.HALF_UP).multiply(step);
  }
}
