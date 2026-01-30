package com.activitytracker.security;

import com.activitytracker.exception.ValidationException;
import java.security.SecureRandom;
import java.util.Base64;
import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;

public final class Pbkdf2PasswordHasher implements PasswordHasher {

  private static final String PREFIX = "pbkdf2_sha256";
  private static final String ALGO = "PBKDF2WithHmacSHA256";

  private static final int ITERATIONS = 120_000;
  private static final int SALT_BYTES = 16;
  private static final int KEY_BITS = 256;

  private final SecureRandom random;

  public Pbkdf2PasswordHasher() {
    this.random = new SecureRandom();
  }

  @Override
  public String hash(char[] password) {
    requirePassword(password);

    byte[] salt = new byte[SALT_BYTES];
    random.nextBytes(salt);

    byte[] dk = pbkdf2(password, salt, ITERATIONS, KEY_BITS);

    return PREFIX
        + "$" + ITERATIONS
        + "$" + Base64.getEncoder().encodeToString(salt)
        + "$" + Base64.getEncoder().encodeToString(dk);
  }

  @Override
  public boolean verify(char[] password, String storedHash) {
    if (password == null || password.length == 0) {
      return false;
    }
    if (storedHash == null || storedHash.isBlank()) {
      return false;
    }

    String[] parts = storedHash.split("\\$");
    if (parts.length != 4) {
      return false;
    }
    if (!PREFIX.equals(parts[0])) {
      return false;
    }

    int iterations;
    try {
      iterations = Integer.parseInt(parts[1]);
    } catch (NumberFormatException ex) {
      return false;
    }

    byte[] salt;
    byte[] expected;
    try {
      salt = Base64.getDecoder().decode(parts[2]);
      expected = Base64.getDecoder().decode(parts[3]);
    } catch (IllegalArgumentException ex) {
      return false;
    }

    byte[] actual = pbkdf2(password, salt, iterations, expected.length * 8);
    return constantTimeEquals(expected, actual);
  }

  private static void requirePassword(char[] password) {
    if (password == null || password.length == 0) {
      throw new ValidationException("Password is required");
    }
  }

  private static byte[] pbkdf2(char[] password, byte[] salt, int iterations, int keyBits) {
    PBEKeySpec spec = new PBEKeySpec(password, salt, iterations, keyBits);
    try {
      SecretKeyFactory skf = SecretKeyFactory.getInstance(ALGO);
      return skf.generateSecret(spec).getEncoded();
    } catch (Exception ex) {
      throw new IllegalStateException("PBKDF2 failed", ex);
    } finally {
      spec.clearPassword();
    }
  }

  private static boolean constantTimeEquals(byte[] a, byte[] b) {
    if (a == null || b == null || a.length != b.length) {
      return false;
    }
    int diff = 0;
    for (int i = 0; i < a.length; i++) {
      diff |= (a[i] ^ b[i]);
    }
    return diff == 0;
  }
}
