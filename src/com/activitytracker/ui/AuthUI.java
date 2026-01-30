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

  public User signUp() {
    AuthService auth = createAuthService();

    while (true) {
      System.out.println(Ansi.purple("\n=== Sign Up ==="));
      String email = ConsoleUtils.readLine(sc, "Email: ");
      String password = ConsoleUtils.readLine(sc, "Password (min 8 chars): ");

      try {
        User user = auth.signUp(email, password);
        repos.flushAll();

        System.out.println(Ansi.yellow("\nVerification code sent to: " + email));

        while (true) {
          String code = ConsoleUtils.readLine(sc, "Enter 6-digit code: ");
          try {
            User verifiedUser = auth.verifyEmail(email, code);
            repos.flushAll();
            System.out.println(Ansi.green("✓ Email verified. Welcome"));
            ConsoleUtils.pause(sc);
            return verifiedUser;
          } catch (ValidationException ex) {
            System.out.println(Ansi.red("✗ " + ex.getMessage()));
            String retry = ConsoleUtils.readLine(sc, "Retry code? (y/n): ");
            if (!retry.equalsIgnoreCase("y")) break;
          }
        }
        return null;
      } catch (ValidationException ex) {
        System.out.println(Ansi.red("✗ " + ex.getMessage()));
        if (ConsoleUtils.shouldExit(sc)) return null;
      }
    }
  }

  public User logIn() {
    AuthService auth = createAuthService();

    while (true) {
      System.out.println(Ansi.purple("\n=== Log In ==="));
      String email = ConsoleUtils.readLine(sc, "Email: ");
      String password = ConsoleUtils.readLine(sc, "Password: ");

      try {
        User user = auth.logIn(email, password);
        repos.flushAll();
        System.out.println(Ansi.green("✓ Logged in successfully"));
        ConsoleUtils.pause(sc);
        ConsoleUtils.clearScreen();
        return user;
      } catch (ValidationException ex) {
        System.out.println(Ansi.red("✗ " + ex.getMessage()));
        if (ConsoleUtils.shouldExit(sc)) return null;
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