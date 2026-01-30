package com.activitytracker.util;

import java.security.SecureRandom;

public final class Codes {

  private static final SecureRandom RANDOM = new SecureRandom();

  private Codes() {
  }

  public static String numeric(int digits) {
    if (digits < 4 || digits > 12) {
      throw new IllegalArgumentException("digits must be in range [4..12]");
    }

    char[] out = new char[digits];
    for (int i = 0; i < digits; i++) {
      out[i] = (char) ('0' + RANDOM.nextInt(10));
    }
    return new String(out);
  }
}
