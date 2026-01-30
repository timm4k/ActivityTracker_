package com.activitytracker.ui;

import com.activitytracker.domain.user.User;
import com.activitytracker.exception.ValidationException;
import com.activitytracker.repository.Repositories;
import com.activitytracker.security.Pbkdf2PasswordHasher;
import com.activitytracker.service.AuthService;
import java.util.Scanner;

public final class AuthUI {

  private final Repositories repos;
  private final Scanner sc;

  public AuthUI(Repositories repos, Scanner sc) {
    this.repos = repos;
    this.sc = sc;
  }

  public void signUp() {
    AuthService auth = createAuthService();

    while (true) {
      System.out.println(Ansi.purple("\n=== Sign Up ==="));
      System.out.println();

      String email = ConsoleUtils.readLine(sc, "Email: ");
      String password = ConsoleUtils.readLine(sc, "Password (min 8 chars): ");

      try {
        auth.signUp(email, password);
        repos.flushAll();

        System.out.println();
        System.out.println(Ansi.green("✓ Registration successful"));
        System.out.println();
        System.out.println(Ansi.yellow("→ Check your email: " + email));
        System.out.println(Ansi.yellow("→ Copy the 6-digit verification code"));
        System.out.println(Ansi.yellow("→ Type 2 to verify your email"));
        System.out.println();
        System.out.println(Ansi.red("⚠ Code expires in 10 minutes"));
        System.out.println();
        ConsoleUtils.pause(sc);
        return;
      } catch (ValidationException ex) {
        System.out.println(Ansi.red("✗ " + ex.getMessage()));
        if (ConsoleUtils.shouldExit(sc)) {
          return;
        }
      }
    }
  }

  public void verifyEmail() {
    AuthService auth = createAuthService();

    while (true) {
      System.out.println(Ansi.purple("\n=== Verify Email ==="));
      System.out.println();

      String email = ConsoleUtils.readLine(sc, "Email: ");
      String code = ConsoleUtils.readLine(sc, "Verification code: ");

      try {
        auth.verifyEmail(email, code);
        repos.flushAll();

        System.out.println();
        System.out.println(Ansi.green("✓ Email verified successfully"));
        System.out.println();
        System.out.println(Ansi.yellow("→ Type 3 to log in"));
        System.out.println();
        ConsoleUtils.pause(sc);
        return;
      } catch (ValidationException ex) {
        System.out.println(Ansi.red("✗ " + ex.getMessage()));
        if (ConsoleUtils.shouldExit(sc)) {
          return;
        }
      }
    }
  }

  public User logIn() {
    AuthService auth = createAuthService();

    while (true) {
      System.out.println(Ansi.purple("\n=== Log In ==="));
      System.out.println();

      String email = ConsoleUtils.readLine(sc, "Email: ");
      String password = ConsoleUtils.readLine(sc, "Password: ");

      try {
        User user = auth.logIn(email, password);
        repos.flushAll();

        System.out.println();
        System.out.println(Ansi.green("✓ Logged in successfully"));
        System.out.println();

        ConsoleUtils.pause(sc);
        ConsoleUtils.clearScreen();

        return user;
      } catch (ValidationException ex) {
        System.out.println(Ansi.red("✗ " + ex.getMessage()));
        if (ConsoleUtils.shouldExit(sc)) {
          return null;
        }
      }
    }
  }

  private AuthService createAuthService() {
    return new AuthService(
        repos.users(),
        repos.tokens(),
        new Pbkdf2PasswordHasher(),
        repos.emailService()
    );
  }
}
