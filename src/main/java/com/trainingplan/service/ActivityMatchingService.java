package com.trainingplan.service;

import com.trainingplan.entity.Activity;
import com.trainingplan.entity.ActivityType;
import com.trainingplan.entity.SessionStatus;
import com.trainingplan.entity.StrengthSession;
import com.trainingplan.repository.ActivityRepository;
import com.trainingplan.repository.StrengthSessionRepository;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class ActivityMatchingService {

  private final ActivityRepository activityRepository;
  private final StrengthSessionRepository strengthSessionRepository;

  @Transactional
  public void match(Activity activity) {
    if (activity.getStrengthSession() != null
        || activity.getActivityType() != ActivityType.STRENGTH_TRAINING) {
      return;
    }

    Instant from = activity.getStartTime().minus(1, ChronoUnit.HOURS);
    Instant to = activity.getStartTime().plus(1, ChronoUnit.HOURS);

    List<StrengthSession> candidates =
        strengthSessionRepository.findUnmatchedCompletedSessions(from, to, SessionStatus.COMPLETED);

    if (candidates.size() != 1) {
      return;
    }

    link(activity, candidates.getFirst());
  }

  @Transactional
  public void match(StrengthSession session) {
    if (session.getActivity() != null || session.getStatus() != SessionStatus.COMPLETED) {
      return;
    }

    Instant from = session.getStartedAt().minus(1, ChronoUnit.HOURS);
    Instant to = session.getStartedAt().plus(1, ChronoUnit.HOURS);

    List<Activity> candidates =
        activityRepository.findUnmatchedStrengthActivities(
            from, to, ActivityType.STRENGTH_TRAINING);

    if (candidates.size() != 1) {
      return;
    }

    link(candidates.getFirst(), session);
  }

  private void link(Activity activity, StrengthSession session) {
    activity.setStrengthSession(session);
    session.setActivity(activity);
  }
}
