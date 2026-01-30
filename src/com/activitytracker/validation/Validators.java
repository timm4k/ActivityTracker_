package com.activitytracker.validation;

import com.activitytracker.exception.ValidationException;
import java.util.regex.Pattern;

public final class Validators {

  private static final Pattern EMAIL =
      Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$");

  private Validators() {
  }

  public static String notBlank(String value, String field) {
    if (value == null || value.trim().isEmpty()) {
      throw new ValidationException(field + " must not be blank");
    }
    return value.trim();
  }

  public static String email(String value) {
    String cleaned = notBlank(value, "email");
    if (!EMAIL.matcher(cleaned).matches()) {
      throw new ValidationException("email is invalid");
    }
    return cleaned.toLowerCase();
  }

  public static int range(int value, int min, int max, String field) {
    if (value < min || value > max) {
      throw new ValidationException(field + " must be in range [" + min + ", " + max + "]");
    }
    return value;
  }
}
