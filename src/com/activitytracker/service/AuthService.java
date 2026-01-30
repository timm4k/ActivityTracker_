package com.activitytracker.service;

import com.activitytracker.domain.auth.EmailVerificationToken;
import com.activitytracker.domain.user.Role;
import com.activitytracker.domain.user.User;
import com.activitytracker.dto.auth.LogIn;
import com.activitytracker.dto.auth.SignUp;
import com.activitytracker.dto.auth.VerifyEmail;
import com.activitytracker.email.EmailService;
import com.activitytracker.exception.ValidationException;
import com.activitytracker.repository.Repository;
import com.activitytracker.security.PasswordHasher;
import com.activitytracker.util.Codes;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Objects;

public final class AuthService {

  private static final Duration VERIFY_TTL = Duration.ofMinutes(10);

  private final Repository<User> users;
  private final Repository<EmailVerificationToken> tokens;
  private final PasswordHasher hasher;
  private final EmailService email;

  public AuthService(
      Repository<User> users,
      Repository<EmailVerificationToken> tokens,
      PasswordHasher hasher,
      EmailService email
  ) {
    this.users = Objects.requireNonNull(users);
    this.tokens = Objects.requireNonNull(tokens);
    this.hasher = Objects.requireNonNull(hasher);
    this.email = Objects.requireNonNull(email);
  }

  public User signUp(String emailRaw, String passwordRaw) {
    SignUp dto = new SignUp(emailRaw, passwordRaw);

    List<User> existing = users.findWhere(u -> equalsEmail(u.getEmail(), dto.getEmail()));
    if (!existing.isEmpty()) {
      throw new ValidationException("User already exists: " + dto.getEmail());
    }

    String passwordHash = hasher.hash(dto.getPassword());

    User user = new User(dto.getEmail(), passwordHash, Role.USER, false);
    users.create(user);

    sendNewCode(user);

    return user;
  }

  public void sendNewCode(User user) {
    String code = Codes.numeric(6);
    EmailVerificationToken token = EmailVerificationToken.create(
        user.getId(),
        user.getEmail(),
        code,
        VERIFY_TTL
    );
    tokens.create(token);

    String subject = "ActivityTracker: verify your email";
    String html = buildVerificationHtml(code, (int) VERIFY_TTL.toMinutes());
    String text = buildVerificationText(code, (int) VERIFY_TTL.toMinutes());

    email.sendHtml(user.getEmail(), subject, html, text);
  }

  public User verifyEmail(String emailRaw, String codeRaw) {
    VerifyEmail dto = new VerifyEmail(emailRaw, codeRaw);

    List<User> found = users.findWhere(u -> equalsEmail(u.getEmail(), dto.getEmail()));
    if (found.isEmpty()) {
      throw new ValidationException("User not found: " + dto.getEmail());
    }
    User user = found.getFirst();

    if (user.isEmailVerified()) {
      return user;
    }

    Instant now = Instant.now();

    List<EmailVerificationToken> list = tokens.findWhere(t ->
        equalsEmail(t.getEmail(), dto.getEmail())
            && t.getCode().equals(dto.getCode())
            && !t.isUsed()
            && !t.isExpired(now)
    );

    if (list.isEmpty()) {
      throw new ValidationException("Invalid or expired code");
    }

    EmailVerificationToken token = list.getFirst();
    token.markUsed(now);
    tokens.update(token);

    user.markEmailVerified();
    users.update(user);

    return user;
  }

  public User logIn(String emailRaw, String passwordRaw) {
    LogIn dto = new LogIn(emailRaw, passwordRaw);

    List<User> found = users.findWhere(u -> equalsEmail(u.getEmail(), dto.getEmail()));
    if (found.isEmpty()) {
      throw new ValidationException("User not found: " + dto.getEmail());
    }

    User user = found.getFirst();

    if (!user.isEmailVerified()) {
      throw new ValidationException("Email is not verified");
    }

    if (!hasher.verify(dto.getPassword(), user.getPasswordHash())) {
      throw new ValidationException("Invalid credentials");
    }

    return user;
  }

  private static boolean equalsEmail(String stored, String normalizedLower) {
    if (stored == null) {
      return false;
    }
    return stored.trim().equalsIgnoreCase(normalizedLower);
  }

  private static String buildVerificationText(String code, int minutes) {
    return "Welcome to ActivityTracker\n\n"
        + "Your email verification code:\n"
        + code + "\n\n"
        + "This code expires in " + minutes + " minutes\n"
        + "If you didn't create this account, ignore this email\n";
  }

  private static String buildVerificationHtml(String code, int minutes) {
    String safeCode = code == null ? "" : code;
    return String.format("""
        <!doctype html>
        <html>
        <head>
          <meta charset="utf-8">
          <meta name="viewport" content="width=device-width, initial-scale=1">
          <title>Verify email</title>
        </head>
        <body style="margin:0;padding:0;background:linear-gradient(135deg, #1a1625 0%%, #0f1419 100%%);font-family:Arial,Helvetica,sans-serif;">
          <div style="max-width:600px;margin:0 auto;padding:24px;">
            <div style="background:linear-gradient(135deg, #2d1b4e 0%%, #1a1235 100%%);border-radius:18px;padding:28px;color:#e5e7eb;box-shadow:0 8px 32px rgba(139, 92, 246, 0.3);">
              <div style="font-size:22px;font-weight:700;margin-bottom:10px;color:#c4b5fd;">Welcome to ActivityTracker</div>
              <div style="font-size:14px;opacity:.9;margin-bottom:18px;">
                Thank you for registering, please verify your email address using the code below:
              </div>
        
              <div style="border:2px dashed #8b5cf6;border-radius:14px;padding:18px;text-align:center;margin:18px 0;background:rgba(139, 92, 246, 0.1);">
                <div style="font-size:34px;letter-spacing:8px;font-weight:800;color:#a78bfa;">%s</div>
              </div>
        
              <div style="font-size:13px;color:#fca5a5;margin-top:8px;">
                ⚠ This code expires in %d minutes
              </div>
        
              <div style="font-size:12px;opacity:.85;margin-top:16px;">
                If you didn't create this account, please ignore this email
              </div>
        
              <div style="font-size:11px;opacity:.6;margin-top:22px;color:#a78bfa;">
                © 2026 ActivityTracker
              </div>
            </div>
          </div>
        </body>
        </html>
        """, safeCode, minutes);
  }
}