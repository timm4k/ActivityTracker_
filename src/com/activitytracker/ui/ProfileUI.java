package com.activitytracker.ui;

import com.activitytracker.domain.user.User;
import com.activitytracker.exception.ValidationException;
import com.activitytracker.repository.Repositories;
import com.activitytracker.service.ProfileService;
import java.util.Scanner;

public final class ProfileUI {

  private final Repositories repos;
  private final Scanner sc;

  public ProfileUI(Repositories repos, Scanner sc) {
    this.repos = repos;
    this.sc = sc;
  }

  public User editProfile(User currentUser) {
    ProfileService service = new ProfileService(repos.users());

    System.out.println(Ansi.purple("\n=== Edit Profile ==="));
    System.out.println();
    System.out.println(Ansi.yellow("Current profile:"));
    System.out.println(Ansi.yellow("  Email: " + currentUser.getEmail()));
    System.out.println(Ansi.yellow(
        "  First name: " + (currentUser.getFirstName() == null ? "(not set)"
            : currentUser.getFirstName())));
    System.out.println(Ansi.yellow(
        "  Last name: " + (currentUser.getLastName() == null ? "(not set)"
            : currentUser.getLastName())));
    System.out.println(Ansi.yellow(
        "  Display name: " + (currentUser.getDisplayName() == null ? "(not set)"
            : currentUser.getDisplayName())));
    System.out.println();

    String firstName = ConsoleUtils.readLineOptional(sc, "First name");
    String lastName = ConsoleUtils.readLineOptional(sc, "Last name");
    String displayName = ConsoleUtils.readLineOptional(sc, "Display name");

    try {
      User updated = service.updateProfile(currentUser.getId(), firstName, lastName, displayName);
      repos.flushAll();

      System.out.println();
      System.out.println(Ansi.green("✓ Profile updated successfully!"));
      System.out.println();
      ConsoleUtils.pause(sc);
      return updated;
    } catch (ValidationException ex) {
      System.out.println(Ansi.red("✗ " + ex.getMessage()));
      ConsoleUtils.pause(sc);
      return currentUser;
    }
  }
}