package com.activitytracker.domain;

import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

public abstract class BaseEntity {

  private final UUID id;
  private final Instant createdAt;
  private Instant updatedAt;

  protected BaseEntity(UUID id) {
    this.id = Objects.requireNonNull(id);
    this.createdAt = Instant.now();
    this.updatedAt = this.createdAt;
  }

  protected BaseEntity() {
    this(UUID.randomUUID());
  }

  public UUID getId() {
    return id;
  }

  public Instant getCreatedAt() {
    return createdAt;
  }

  public Instant getUpdatedAt() {
    return updatedAt;
  }

  protected void touch() {
    this.updatedAt = Instant.now();
  }
}
