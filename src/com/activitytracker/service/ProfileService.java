package com.activitytracker.service;

import com.activitytracker.domain.user.User;
import com.activitytracker.exception.ValidationException;
import com.activitytracker.repository.Repository;
import java.util.Objects;
import java.util.UUID;

public final class ProfileService {

  private final Repository<User> users;

  public ProfileService(Repository<User> users) {
    this.users = Objects.requireNonNull(users);
  }

  public User updateProfile(UUID userId, String firstName, String lastName, String displayName) {
    if (userId == null) {
      throw new ValidationException("User id is required");
    }

    User user = users.findById(userId)
        .orElseThrow(() -> new ValidationException("User not found: " + userId));

    user.updateProfile(firstName, lastName, displayName);
    users.update(user);
    return user;
  }

  public User getUser(UUID userId) {
    if (userId == null) {
      throw new ValidationException("User id is required");
    }
    return users.findById(userId)
        .orElseThrow(() -> new ValidationException("User not found: " + userId));
  }
}