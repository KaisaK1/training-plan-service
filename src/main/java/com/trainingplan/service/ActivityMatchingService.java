package com.trainingplan.service;

import com.trainingplan.entity.Activity;
import com.trainingplan.entity.ActivityType;
import com.trainingplan.entity.SessionStatus;
import com.trainingplan.entity.StrengthSession;
import com.trainingplan.repository.ActivityRepository;
import com.trainingplan.repository.StrengthSessionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
public class ActivityMatchingService {

    private final ActivityRepository activityRepository;
    private final StrengthSessionRepository strengthSessionRepository;

    @Transactional
    public void match(Activity activity) {
        if (activity.getStrengthSession() != null || activity.getActivityType() != ActivityType.STRENGTH_TRAINING) {
            return;
        }

        LocalDateTime from = activity.getStartTime().minusHours(1);
        LocalDateTime to = activity.getStartTime().plusHours(1);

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

        LocalDateTime from = session.getStartedAt().minusHours(1);
        LocalDateTime to = session.getStartedAt().plusHours(1);

        List<Activity> candidates =
                activityRepository.findUnmatchedStrengthActivities(from, to, ActivityType.STRENGTH_TRAINING);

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
