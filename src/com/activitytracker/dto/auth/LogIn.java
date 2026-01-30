package com.activitytracker.dto.auth;

import com.activitytracker.validation.Validators;
import java.util.Arrays;

public final class LogIn {

  private final String email;
  private final char[] password;

  public LogIn(String email, String password) {
    this.email = Validators.email(email);
    this.password = Validators.notBlank(password, "password").toCharArray();
  }

  public String getEmail() {
    return email;
  }

  public char[] getPassword() {
    return password.clone();
  }

  public void clear() {
    Arrays.fill(password, '\0');
  }
}