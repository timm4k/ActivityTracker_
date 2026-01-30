package com.activitytracker.domain.auth;

import com.activitytracker.domain.BaseEntity;
import com.activitytracker.exception.ValidationException;
import com.activitytracker.validation.Validators;
import java.time.Duration;
import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

public final class EmailVerificationToken extends BaseEntity {

  private final UUID userId;
  private final String email;
  private final String code;
  private final Instant expiresAt;
  private Instant usedAt;

  private EmailVerificationToken(UUID userId, String email, String code, Instant expiresAt) {
    super();
    this.userId = Objects.requireNonNull(userId, "userId");
    this.email = Validators.email(email);
    this.code = Validators.notBlank(code, "code");
    this.expiresAt = Objects.requireNonNull(expiresAt, "expiresAt");
    this.usedAt = null;
  }

  public static EmailVerificationToken create(
      UUID userId,
      String email,
      String code,
      Duration ttl
  ) {
    Objects.requireNonNull(ttl, "ttl");
    if (ttl.isZero() || ttl.isNegative()) {
      throw new IllegalArgumentException("ttl must be positive");
    }
    Instant expiresAt = Instant.now().plus(ttl);
    return new EmailVerificationToken(userId, email, code, expiresAt);
  }

  public UUID getUserId() {
    return userId;
  }

  public String getEmail() {
    return email;
  }

  public String getCode() {
    return code;
  }

  public boolean isUsed() {
    return usedAt != null;
  }

  public boolean isExpired(Instant now) {
    Objects.requireNonNull(now, "now");
    return now.isAfter(expiresAt);
  }

  public void markUsed(Instant now) {
    Objects.requireNonNull(now, "now");
    if (isUsed()) {
      return;
    }
    if (isExpired(now)) {
      throw new ValidationException("Verification code is expired");
    }
    usedAt = now;
    touch();
  }
}
