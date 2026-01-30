package com.activitytracker.domain.user;

import com.activitytracker.domain.BaseEntity;
import com.activitytracker.validation.Validators;
import java.util.Objects;

public final class User extends BaseEntity {

  private final String email;
  private final String passwordHash;
  private final Role role;
  private boolean emailVerified;

  private String firstName;
  private String lastName;
  private String displayName;

  public User(String email, String passwordHash, Role role, boolean emailVerified) {
    this(email, passwordHash, role, emailVerified, null, null, null);
  }

  public User(
      String email,
      String passwordHash,
      Role role,
      boolean emailVerified,
      String firstName,
      String lastName,
      String displayName
  ) {
    super();
    this.email = Validators.email(email);
    this.passwordHash = Validators.notBlank(passwordHash, "passwordHash");
    this.role = Objects.requireNonNull(role);
    this.emailVerified = emailVerified;
    this.firstName = normalize(firstName);
    this.lastName = normalize(lastName);
    this.displayName = normalize(displayName);
  }

  public String getEmail() {
    return email;
  }

  public String getPasswordHash() {
    return passwordHash;
  }

  public boolean isEmailVerified() {
    return emailVerified;
  }

  public String getFirstName() {
    return firstName;
  }

  public String getLastName() {
    return lastName;
  }

  public String getDisplayName() {
    return displayName;
  }

  public String getEffectiveDisplayName() {
    if (displayName != null && !displayName.isBlank()) {
      return displayName;
    }
    if (firstName != null && !firstName.isBlank()) {
      return firstName;
    }
    return email;
  }

  public void markEmailVerified() {
    if (!emailVerified) {
      emailVerified = true;
      touch();
    }
  }

  public void updateProfile(String firstName, String lastName, String displayName) {
    this.firstName = normalize(firstName);
    this.lastName = normalize(lastName);
    this.displayName = normalize(displayName);
    touch();
  }

  private static String normalize(String value) {
    if (value == null) {
      return null;
    }
    String t = value.trim();
    return t.isEmpty() ? null : t;
  }
}
