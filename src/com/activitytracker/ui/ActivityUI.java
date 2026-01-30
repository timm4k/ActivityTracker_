package com.activitytracker.ui;

import com.activitytracker.domain.activity.Activity;
import com.activitytracker.domain.activity.ActivityType;
import com.activitytracker.domain.user.User;
import com.activitytracker.exception.ValidationException;
import com.activitytracker.repository.Repositories;
import com.activitytracker.service.ActivityService;
import java.util.List;
import java.util.Scanner;
import java.util.UUID;

public final class ActivityUI {

  private final Repositories repos;
  private final Scanner sc;

  public ActivityUI(Repositories repos, Scanner sc) {
    this.repos = repos;
    this.sc = sc;
  }

  public void listMyActivities(User currentUser) {
    ActivityService service = new ActivityService(repos.activities(), repos.users());
    List<Activity> list = service.listByUserId(currentUser.getId());

    System.out.println(Ansi.purple("\n=== My Activities ==="));
    System.out.println();

    if (list.isEmpty()) {
      System.out.println(Ansi.yellow("No activities found"));
      System.out.println();
      ConsoleUtils.pause(sc);
      return;
    }

    ConsoleTable table = new ConsoleTable(List.of("ID", "TYPE", "NAME", "DESCRIPTION"));
    for (Activity a : list) {
      table.addRow(List.of(
          shortId(a.getId()),
          a.getTypeDisplay(),
          a.getName(),
          a.getDescription() == null ? "" : a.getDescription()
      ));
    }

    System.out.print(table.render());
    System.out.println();
    ConsoleUtils.pause(sc);
  }

  public void createActivity(User currentUser) {
    ActivityService service = new ActivityService(repos.activities(), repos.users());

    System.out.println(Ansi.purple("\n=== Create Activity ==="));
    System.out.println();

    String name = ConsoleUtils.readLine(sc, "Activity name: ");
    String description = ConsoleUtils.readLineOptional(sc, "Description");

    System.out.println();
    System.out.println(Ansi.yellow("Available types:"));
    for (ActivityType type : ActivityType.values()) {
      System.out.println(Ansi.yellow("  " + type.name()));
    }
    System.out.println();

    String typeStr = ConsoleUtils.readLine(sc, "Activity type: ").toUpperCase();

    ActivityType type;
    try {
      type = ActivityType.valueOf(typeStr);
    } catch (IllegalArgumentException ex) {
      System.out.println(Ansi.red("✗ Invalid activity type"));
      ConsoleUtils.pause(sc);
      return;
    }

    String customTypeName = null;
    if (type == ActivityType.OTHER) {
      customTypeName = ConsoleUtils.readLine(sc, "Custom type name: ");
    }

    try {
      Activity created = service.create(currentUser.getId(), name, type, description,
          customTypeName);
      repos.flushAll();

      System.out.println();
      System.out.println(Ansi.green("✓ Activity created successfully"));
      System.out.println(Ansi.yellow("ID: " + shortId(created.getId())));
      System.out.println();
      ConsoleUtils.pause(sc);
    } catch (ValidationException ex) {
      System.out.println(Ansi.red("✗ " + ex.getMessage()));
      ConsoleUtils.pause(sc);
    }
  }

  public void editActivity(User currentUser) {
    ActivityService service = new ActivityService(repos.activities(), repos.users());

    System.out.println(Ansi.purple("\n=== Edit Activity ==="));
    System.out.println();

    listMyActivities(currentUser);

    String idStr = ConsoleUtils.readLine(sc, "Activity ID to edit (5 chars): ");

    UUID activityId = findActivityByShortId(currentUser, idStr);
    if (activityId == null) {
      System.out.println(Ansi.red("✗ Activity not found with ID: " + idStr));
      ConsoleUtils.pause(sc);
      return;
    }

    String newName = ConsoleUtils.readLine(sc, "New name: ");
    String newDescription = ConsoleUtils.readLineOptional(sc, "New description");

    try {
      Activity updated = service.update(activityId, currentUser.getId(), newName, newDescription);
      repos.flushAll();

      System.out.println();
      System.out.println(Ansi.green("✓ Activity updated successfully"));
      System.out.println(Ansi.yellow("ID: " + shortId(updated.getId())));
      System.out.println();
      ConsoleUtils.pause(sc);
    } catch (ValidationException ex) {
      System.out.println(Ansi.red("✗ " + ex.getMessage()));
      ConsoleUtils.pause(sc);
    }
  }

  public void deleteActivity(User currentUser) {
    ActivityService service = new ActivityService(repos.activities(), repos.users());

    System.out.println(Ansi.purple("\n=== Delete Activity ==="));
    System.out.println();

    listMyActivities(currentUser);

    String idStr = ConsoleUtils.readLine(sc, "Activity ID to delete (5 chars): ");

    UUID activityId = findActivityByShortId(currentUser, idStr);
    if (activityId == null) {
      System.out.println(Ansi.red("✗ Activity not found with ID: " + idStr));
      ConsoleUtils.pause(sc);
      return;
    }

    String confirm = ConsoleUtils.readLine(sc, "Are you sure? (yes/no): ").trim().toLowerCase();
    boolean ok = "yes".equals(confirm) || "y".equals(confirm);
    if (!ok) {
      System.out.println(Ansi.yellow("Cancelled"));
      ConsoleUtils.pause(sc);
      return;
    }

    try {
      boolean deleted = service.deleteById(activityId, currentUser.getId());
      repos.flushAll();

      System.out.println();
      if (deleted) {
        System.out.println(Ansi.green("✓ Activity deleted successfully"));
      } else {
        System.out.println(Ansi.yellow("Activity not found"));
      }
      System.out.println();
      ConsoleUtils.pause(sc);
    } catch (ValidationException ex) {
      System.out.println(Ansi.red("✗ " + ex.getMessage()));
      ConsoleUtils.pause(sc);
    }
  }

  private UUID findActivityByShortId(User currentUser, String shortId) {
    if (shortId == null || shortId.length() < 5) {
      return null;
    }

    ActivityService service = new ActivityService(repos.activities(), repos.users());
    List<Activity> list = service.listByUserId(currentUser.getId());

    String normalized = shortId.trim().toLowerCase();

    for (Activity a : list) {
      if (shortId(a.getId()).equalsIgnoreCase(normalized)) {
        return a.getId();
      }
    }

    return null;
  }

  private static String shortId(UUID id) {
    return id.toString().substring(0, 5);
  }
}
