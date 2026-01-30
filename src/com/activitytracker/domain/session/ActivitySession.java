package com.activitytracker.domain.session;

import com.activitytracker.domain.BaseEntity;
import java.time.Duration;
import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

public final class ActivitySession extends BaseEntity {

  private final UUID userId;
  private final UUID activityId;
  private final Instant startedAt;
  private Instant endedAt;
  private SessionMetrics metrics;
  private Duration duration;

  public ActivitySession(UUID userId, UUID activityId, Instant startedAt) {
    super();
    this.userId = Objects.requireNonNull(userId, "userId is required");
    this.activityId = Objects.requireNonNull(activityId, "activityId is required");
    this.startedAt = Objects.requireNonNull(startedAt, "startedAt is required");
    this.endedAt = null;
    this.metrics = null;
    this.duration = null;
  }

  public UUID getUserId() {
    return userId;
  }

  public UUID getActivityId() {
    return activityId;
  }

  public Instant getStartedAt() {
    return startedAt;
  }

  public Instant getEndedAt() {
    return endedAt;
  }

  public SessionMetrics getMetrics() {
    return metrics;
  }

  public Duration getDuration() {
    return duration;
  }

  public boolean isFinished() {
    return endedAt != null && metrics != null;
  }

  public void finish(Instant endedAt, SessionMetrics metrics, Duration duration) {
    if (isFinished()) {
      throw new IllegalStateException("Session already finished");
    }
    this.endedAt = Objects.requireNonNull(endedAt, "endedAt is required");
    this.metrics = Objects.requireNonNull(metrics, "metrics is required");
    this.duration = duration;
    touch();
  }

  public double overallScore() {
    if (!isFinished()) {
      return 0.0;
    }
    return metrics.overallScore();
  }
}