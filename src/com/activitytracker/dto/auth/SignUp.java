package com.activitytracker.dto.auth;

import com.activitytracker.exception.ValidationException;
import com.activitytracker.validation.Validators;
import java.util.Arrays;

public final class SignUp {

  private final String email;
  private final char[] password;

  public SignUp(String email, String password) {
    this.email = Validators.email(email);
    this.password = validatePassword(password);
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

  private static char[] validatePassword(String password) {
    String p = Validators.notBlank(password, "password");
    if (p.length() < 8) {
      throw new ValidationException("Password must be at least 8 characters");
    }
    return p.toCharArray();
  }
}