package com.activitytracker.dto.session;

import com.activitytracker.exception.ValidationException;
import java.time.Instant;
import java.util.UUID;

public final class StartSession {

  private final UUID userId;
  private final UUID activityId;
  private final Instant startedAt;

  public StartSession(UUID userId, UUID activityId, Instant startedAt) {
    if (userId == null) {
      throw new ValidationException("User id is required");
    }
    if (activityId == null) {
      throw new ValidationException("Activity id is required");
    }
    if (startedAt == null) {
      throw new ValidationException("startedAt is required");
    }
    this.userId = userId;
    this.activityId = activityId;
    this.startedAt = startedAt;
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
}