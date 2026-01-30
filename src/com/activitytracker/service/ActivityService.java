package com.activitytracker.service;

import com.activitytracker.domain.activity.Activity;
import com.activitytracker.domain.activity.ActivityType;
import com.activitytracker.domain.user.User;
import com.activitytracker.exception.ValidationException;
import com.activitytracker.repository.Repository;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

public final class ActivityService {

  private final Repository<Activity> activities;
  private final Repository<User> users;

  public ActivityService(Repository<Activity> activities, Repository<User> users) {
    this.activities = Objects.requireNonNull(activities);
    this.users = Objects.requireNonNull(users);
  }

  public List<Activity> listByUserId(UUID userId) {
    if (userId == null) {
      throw new ValidationException("User id is required");
    }
    return activities.findWhere(a -> a.getUserId().equals(userId));
  }

  public Activity create(UUID userId, String name, ActivityType type, String description,
      String customTypeName) {
    if (userId == null) {
      throw new ValidationException("User id is required");
    }
    if (users.findById(userId).isEmpty()) {
      throw new ValidationException("User not found: " + userId);
    }

    String n = requireName(name);

    if (type == null) {
      throw new ValidationException("Activity type is required");
    }

    String desc = normalizeNullable(description);

    if (type == ActivityType.OTHER) {
      String key = normalizeNullable(customTypeName);
      if (key == null) {
        throw new ValidationException("customTypeName is required when type is OTHER");
      }
      Activity activity = new Activity(userId, n, type, desc, key);
      activities.create(activity);
      return activity;
    }

    Activity activity = new Activity(userId, n, type, desc);
    activities.create(activity);
    return activity;
  }

  public Activity update(UUID activityId, UUID userId, String name, String description) {
    if (activityId == null) {
      throw new ValidationException("Activity id is required");
    }
    if (userId == null) {
      throw new ValidationException("User id is required");
    }

    Activity a = activities.findById(activityId).orElse(null);
    if (a == null) {
      throw new ValidationException("Activity not found: " + activityId);
    }
    if (!a.getUserId().equals(userId)) {
      throw new ValidationException("No access to this activity");
    }

    String n = requireName(name);
    String desc = normalizeNullable(description);

    ActivityType type = a.getType();

    Activity updated;
    if (type == ActivityType.OTHER) {
      updated = new Activity(userId, n, type, desc, a.getCustomTypeName());
    } else {
      updated = new Activity(userId, n, type, desc);
    }

    forceId(updated, a.getId());
    activities.update(updated);
    return updated;
  }

  public boolean deleteById(UUID activityId, UUID userId) {
    if (activityId == null) {
      throw new ValidationException("Activity id is required");
    }
    if (userId == null) {
      throw new ValidationException("User id is required");
    }

    Activity a = activities.findById(activityId).orElse(null);
    if (a == null) {
      return false;
    }
    if (!a.getUserId().equals(userId)) {
      throw new ValidationException("No access to this activity");
    }

    return activities.deleteById(activityId);
  }

  private static void forceId(Activity target, UUID id) {
    try {
      var f = target.getClass().getSuperclass().getDeclaredField("id");
      f.setAccessible(true);
      f.set(target, id);
    } catch (Exception ex) {
      throw new ValidationException("Cannot set id for update");
    }
  }

  private static String normalizeNullable(String value) {
    if (value == null) {
      return null;
    }
    String t = value.trim();
    return t.isEmpty() ? null : t;
  }

  private static String requireName(String value) {
    if (value == null || value.isBlank()) {
      throw new ValidationException("Name is required");
    }
    return value.trim();
  }
}
