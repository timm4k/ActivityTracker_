package com.activitytracker.dto.auth;

import com.activitytracker.validation.Validators;

public final class VerifyEmail {

  private final String email;
  private final String code;

  public VerifyEmail(String email, String code) {
    this.email = Validators.email(email);
    this.code = Validators.notBlank(code, "code");
  }

  public String getEmail() {
    return email;
  }

  public String getCode() {
    return code;
  }
}
