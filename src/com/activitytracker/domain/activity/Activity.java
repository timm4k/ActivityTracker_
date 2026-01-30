package com.activitytracker.domain.activity;

import com.activitytracker.domain.BaseEntity;
import com.activitytracker.validation.Validators;
import java.util.Objects;
import java.util.UUID;

public final class Activity extends BaseEntity {

  private final UUID userId;
  private final String name;
  private final ActivityType type;
  private final String description;
  private final String customTypeName;

  public Activity(UUID userId, String name, ActivityType type, String description) {
    this(userId, name, type, description, null);
  }

  public Activity(
      UUID userId,
      String name,
      ActivityType type,
      String description,
      String customTypeName
  ) {
    super();
    this.userId = Objects.requireNonNull(userId);
    this.name = Validators.notBlank(name, "name");
    this.type = Objects.requireNonNull(type);
    this.description = normalizeText(description);
    this.customTypeName = type == ActivityType.OTHER ? normalizeText(customTypeName) : null;
  }

  public UUID getUserId() {
    return userId;
  }

  public String getName() {
    return name;
  }

  public ActivityType getType() {
    return type;
  }

  public String getDescription() {
    return description;
  }

  public String getCustomTypeName() {
    return customTypeName;
  }

  public String getTypeDisplay() {
    if (type != ActivityType.OTHER) {
      return type.name();
    }
    return customTypeName == null ? "OTHER" : "OTHER (" + customTypeName + ")";
  }

  private static String normalizeText(String value) {
    if (value == null) {
      return null;
    }
    String trimmed = value.trim();
    return trimmed.isEmpty() ? null : trimmed;
  }
}
