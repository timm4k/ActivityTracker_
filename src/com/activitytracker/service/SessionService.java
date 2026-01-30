package com.activitytracker.service;

import com.activitytracker.domain.activity.Activity;
import com.activitytracker.domain.session.ActivitySession;
import com.activitytracker.domain.session.SessionMetrics;
import com.activitytracker.dto.session.FinishSession;
import com.activitytracker.dto.session.StartSession;
import com.activitytracker.exception.ValidationException;
import com.activitytracker.repository.Repository;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

public final class SessionService {

  private final Repository<ActivitySession> sessions;
  private final Repository<Activity> activities;

  public SessionService(Repository<ActivitySession> sessions, Repository<Activity> activities) {
    this.sessions = Objects.requireNonNull(sessions);
    this.activities = Objects.requireNonNull(activities);
  }

  public ActivitySession start(StartSession dto) {
    Objects.requireNonNull(dto, "StartSession DTO is required");

    Activity activity = activities.findById(dto.getActivityId())
        .orElseThrow(() -> new ValidationException("Activity not found: " + dto.getActivityId()));

    if (!activity.getUserId().equals(dto.getUserId())) {
      throw new ValidationException("Activity does not belong to current user");
    }

    ActivitySession session = new ActivitySession(dto.getUserId(), dto.getActivityId(),
        dto.getStartedAt());
    sessions.create(session);
    return session;
  }

  public ActivitySession finish(FinishSession dto) {
    Objects.requireNonNull(dto, "FinishSession DTO is required");

    ActivitySession session = sessions.findById(dto.sessionId())
        .orElseThrow(() -> new ValidationException("Session not found: " + dto.sessionId()));

    SessionMetrics metrics = new SessionMetrics(
        dto.mood(),
        dto.energy(),
        dto.productivity(),
        dto.enjoyment(),
        dto.stress(),
        dto.focus(),
        dto.anxiety(),
        dto.calmness(),
        dto.moodNote(),
        dto.bodyState(),
        dto.thoughts(),
        dto.emotions(),
        dto.obstacles(),
        dto.helped(),
        dto.nextTime(),
        dto.emotionTags()
    );

    session.finish(dto.endedAt(), metrics, dto.duration());
    sessions.update(session);
    return session;
  }

  public List<ActivitySession> listByUserId(UUID userId) {
    if (userId == null) {
      throw new ValidationException("User id is required");
    }
    return sessions.findWhere(s -> s.getUserId().equals(userId));
  }
}