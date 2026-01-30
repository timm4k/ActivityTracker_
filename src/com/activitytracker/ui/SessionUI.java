package com.activitytracker.ui;

import com.activitytracker.domain.activity.Activity;
import com.activitytracker.domain.activity.ActivityType;
import com.activitytracker.domain.session.ActivitySession;
import com.activitytracker.domain.user.User;
import com.activitytracker.dto.session.FinishSession;
import com.activitytracker.dto.session.StartSession;
import com.activitytracker.exception.ValidationException;
import com.activitytracker.repository.Repositories;
import com.activitytracker.service.ActivityService;
import com.activitytracker.service.SessionService;
import com.activitytracker.service.StatisticsService;
import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.Scanner;
import java.util.UUID;

public final class SessionUI {

  private final Repositories repos;
  private final Scanner sc;

  public SessionUI(Repositories repos, Scanner sc) {
    this.repos = repos;
    this.sc = sc;
  }

  public void startSession(User currentUser) {
    ActivityService activityService = new ActivityService(repos.activities(), repos.users());
    SessionService sessionService = new SessionService(repos.sessions(), repos.activities());

    List<Activity> myActivities = activityService.listByUserId(currentUser.getId());

    System.out.println(Ansi.purple("\n=== Start Session ==="));
    System.out.println();

    if (myActivities.isEmpty()) {
      System.out.println(Ansi.yellow("No activities found Create one first"));
      ConsoleUtils.pause(sc);
      return;
    }

    ConsoleTable table = new ConsoleTable(List.of("ID", "TYPE", "NAME"));
    for (Activity a : myActivities) {
      table.addRow(List.of(shortId(a.getId()), a.getTypeDisplay(), a.getName()));
    }
    System.out.print(table.render());
    System.out.println();

    String idStr = ConsoleUtils.readLine(sc, "Activity ID (5 chars): ");

    UUID activityId = findActivityByShortId(currentUser, idStr);
    if (activityId == null) {
      System.out.println(Ansi.red("✗ Activity not found with ID: " + idStr));
      ConsoleUtils.pause(sc);
      return;
    }

    try {
      StartSession dto = new StartSession(currentUser.getId(), activityId, Instant.now());
      sessionService.start(dto);
      repos.flushAll();

      System.out.println();
      System.out.println(Ansi.green("✓ Session started successfully"));
      System.out.println();
      ConsoleUtils.pause(sc);

    } catch (ValidationException ex) {
      System.out.println(Ansi.red("✗ " + ex.getMessage()));
      ConsoleUtils.pause(sc);
    }
  }

  public void finishSession(User currentUser) {
    SessionService sessionService = new SessionService(repos.sessions(), repos.activities());

    List<ActivitySession> myActive = repos.sessions().findWhere(s ->
        s.getUserId().equals(currentUser.getId()) && !s.isFinished()
    );

    System.out.println(Ansi.purple("\n=== Finish Session ==="));
    System.out.println();

    if (myActive.isEmpty()) {
      System.out.println(Ansi.yellow("No active sessions found"));
      ConsoleUtils.pause(sc);
      return;
    }

    ConsoleTable table = new ConsoleTable(List.of("ID", "ACTIVITY", "STARTED"));
    for (ActivitySession s : myActive) {
      Activity activity = repos.activities().findById(s.getActivityId()).orElse(null);
      String activityName = activity != null ? activity.getName() : "Unknown";
      table.addRow(List.of(
          shortId(s.getId()),
          activityName,
          s.getStartedAt().toString()
      ));
    }
    System.out.print(table.render());
    System.out.println();

    String idStr = ConsoleUtils.readLine(sc, "Session ID (5 chars): ");

    UUID sessionId = findSessionByShortId(myActive, idStr);
    if (sessionId == null) {
      System.out.println(Ansi.red("✗ Session not found with ID: " + idStr));
      ConsoleUtils.pause(sc);
      return;
    }

    try {
      System.out.println();
      System.out.println(Ansi.yellow("Rating scale: 1 (worst) to 10 (best)"));
      System.out.println();

      int mood = ConsoleUtils.readInt(sc, "Mood (1-10): ", 1, 10);
      int energy = ConsoleUtils.readInt(sc, "Energy (1-10): ", 1, 10);
      int productivity = ConsoleUtils.readInt(sc, "Productivity (1-10): ", 1, 10);
      int enjoyment = ConsoleUtils.readInt(sc, "Enjoyment (1-10): ", 1, 10);

      int stress = ConsoleUtils.readInt(sc, "Stress (1-10): ", 1, 10);
      int focus = ConsoleUtils.readInt(sc, "Focus (1-10): ", 1, 10);
      int anxiety = ConsoleUtils.readInt(sc, "Anxiety (1-10): ", 1, 10);
      int calmness = ConsoleUtils.readInt(sc, "Calmness (1-10): ", 1, 10);

      System.out.println();
      Duration duration = ConsoleUtils.readDuration(sc, "Duration (MM:SS, e.g. 05:30): ");

      String note = null;
      String body = null;
      String thoughts = null;
      String emotions = null;
      String obstacles = null;
      String helped = null;
      String next = null;
      List<String> tags = List.of();

      System.out.println();
      if (askYesNo(sc)) {
        System.out.println();
        note = ConsoleUtils.readLineOptional(sc, "Mood note");
        body = ConsoleUtils.readLineOptional(sc, "Body state");
        thoughts = ConsoleUtils.readLineOptional(sc, "Thoughts");
        emotions = ConsoleUtils.readLineOptional(sc, "Emotions");
        obstacles = ConsoleUtils.readLineOptional(sc, "Obstacles");
        helped = ConsoleUtils.readLineOptional(sc, "What helped");
        next = ConsoleUtils.readLineOptional(sc, "Next time");
        tags = ConsoleUtils.readTags(sc, "Emotion tags (comma-separated): ");
      }

      FinishSession dto = new FinishSession(
          sessionId,
          Instant.now(),
          mood, energy, productivity, enjoyment,
          stress, focus, anxiety, calmness,
          note, body, thoughts, emotions,
          obstacles, helped, next,
          tags,
          duration
      );

      ActivitySession finished = sessionService.finish(dto);
      repos.flushAll();

      System.out.println();
      System.out.println(Ansi.green("✓ Session finished successfully"));
      System.out.println(
          Ansi.yellow("Overall score: " + String.format("%.2f", finished.overallScore())));
      System.out.println();
      ConsoleUtils.pause(sc);

    } catch (ValidationException | IllegalArgumentException ex) {
      System.out.println(Ansi.red("✗ " + ex.getMessage()));
      ConsoleUtils.pause(sc);
    }
  }

  public void listMySessions(User currentUser) {
    SessionService sessionService = new SessionService(repos.sessions(), repos.activities());
    List<ActivitySession> list = sessionService.listByUserId(currentUser.getId());

    System.out.println(Ansi.purple("\n=== My Sessions ==="));
    System.out.println();

    if (list.isEmpty()) {
      System.out.println(Ansi.yellow("No sessions found"));
      ConsoleUtils.pause(sc);
      return;
    }

    ConsoleTable table = new ConsoleTable(
        List.of("ID", "ACTIVITY", "STARTED", "ENDED", "DURATION", "SCORE"));
    for (ActivitySession s : list) {
      Activity activity = repos.activities().findById(s.getActivityId()).orElse(null);
      String activityName = activity != null ? activity.getName() : "Unknown";
      String durationStr = s.getDuration() != null ? formatDuration(s.getDuration()) : "-";
      table.addRow(List.of(
          shortId(s.getId()),
          activityName,
          s.getStartedAt().toString().substring(0, 16),
          s.getEndedAt() == null ? "Active" : s.getEndedAt().toString().substring(0, 16),
          durationStr,
          s.isFinished() ? String.format("%.2f", s.overallScore()) : "-"
      ));
    }

    System.out.print(table.render());
    System.out.println();
    ConsoleUtils.pause(sc);
  }

  public void showStatistics(User currentUser) {
    StatisticsService statsService = new StatisticsService(repos.sessions(), repos.activities());

    System.out.println(Ansi.purple("\n=== Statistics ==="));
    System.out.println();
    System.out.println(Ansi.yellow("Filter by:"));
    System.out.println(Ansi.yellow("  0. All activities"));

    ActivityType[] types = ActivityType.values();
    for (int i = 0; i < types.length; i++) {
      System.out.println(Ansi.yellow("  " + (i + 1) + ". " + types[i].name()));
    }
    System.out.println();

    String choice = ConsoleUtils.readLine(sc, " > ").trim();

    ActivityType filterType = null;
    if (!"0".equals(choice)) {
      try {
        int index = Integer.parseInt(choice) - 1;
        if (index >= 0 && index < types.length) {
          filterType = types[index];
        } else {
          System.out.println(Ansi.red("Invalid choice"));
          ConsoleUtils.pause(sc);
          return;
        }
      } catch (NumberFormatException ex) {
        System.out.println(Ansi.red("Invalid choice"));
        ConsoleUtils.pause(sc);
        return;
      }
    }

    StatisticsService.UserStatistics stats = statsService.getUserStatistics(currentUser.getId(),
        filterType);

    System.out.println();
    System.out.println(Ansi.purple(
        "=== Statistics" + (filterType != null ? " (" + filterType + ")" : " (All)") + " ==="));
    System.out.println();

    if (stats.totalSessions() == 0) {
      System.out.println(Ansi.yellow("No completed sessions"));
      ConsoleUtils.pause(sc);
      return;
    }

    System.out.println(Ansi.purple("Sessions:"));
    System.out.println();

    ConsoleTable sessionsTable = new ConsoleTable(
        List.of("ID", "ACTIVITY", "DATE", "DURATION", "SCORE"));
    for (ActivitySession s : stats.sessions()) {
      Activity activity = repos.activities().findById(s.getActivityId()).orElse(null);
      String activityName = activity != null ? activity.getName() : "Unknown";
      String durationStr = s.getDuration() != null ? formatDuration(s.getDuration()) : "-";
      String date = s.getStartedAt().toString().substring(0, 10);
      sessionsTable.addRow(List.of(
          shortId(s.getId()),
          activityName,
          date,
          durationStr,
          String.format("%.2f", s.overallScore())
      ));
    }

    System.out.print(sessionsTable.render());
    System.out.println();

    System.out.println(Ansi.purple("Summary:"));
    System.out.println();

    ConsoleTable statsTable = new ConsoleTable(List.of("METRIC", "VALUE"));
    statsTable.addRow(List.of("Total sessions", String.valueOf(stats.totalSessions())));
    statsTable.addRow(List.of("Average score", String.format("%.2f", stats.avgScore())));
    statsTable.addRow(List.of("Best score", String.format("%.2f", stats.maxScore())));
    statsTable.addRow(List.of("Worst score", String.format("%.2f", stats.minScore())));
    statsTable.addRow(List.of("Total time", formatDuration(stats.totalTime())));
    statsTable.addRow(List.of("Average time", formatDuration(stats.avgTime())));

    System.out.print(statsTable.render());
    System.out.println();

    if (filterType == null && !stats.sessionsByType().isEmpty()) {
      System.out.println(Ansi.purple("By activity type:"));
      System.out.println();
      ConsoleTable typeTable = new ConsoleTable(List.of("TYPE", "COUNT"));
      for (var entry : stats.sessionsByType().entrySet()) {
        typeTable.addRow(List.of(entry.getKey().toString(), String.valueOf(entry.getValue())));
      }
      System.out.print(typeTable.render());
      System.out.println();
    }

    ConsoleUtils.pause(sc);
  }

  public void trackProductivity(User currentUser) {
    StatisticsService statsService = new StatisticsService(repos.sessions(), repos.activities());

    System.out.println(Ansi.purple("\n=== Track Productivity ==="));
    System.out.println();
    System.out.println(Ansi.yellow("Filter by:"));
    System.out.println(Ansi.yellow("  0. All activities"));

    ActivityType[] types = ActivityType.values();
    for (int i = 0; i < types.length; i++) {
      System.out.println(Ansi.yellow("  " + (i + 1) + ". " + types[i].name()));
    }
    System.out.println();

    String filterChoice = ConsoleUtils.readLine(sc, " > ").trim();

    ActivityType filterType = null;
    if (!"0".equals(filterChoice)) {
      try {
        int index = Integer.parseInt(filterChoice) - 1;
        if (index >= 0 && index < types.length) {
          filterType = types[index];
        } else {
          System.out.println(Ansi.red("Invalid choice"));
          ConsoleUtils.pause(sc);
          return;
        }
      } catch (NumberFormatException ex) {
        System.out.println(Ansi.red("Invalid choice"));
        ConsoleUtils.pause(sc);
        return;
      }
    }

    System.out.println();
    System.out.println(Ansi.yellow("Select period:"));
    System.out.println(Ansi.yellow("  1. Last 7 days"));
    System.out.println(Ansi.yellow("  2. Last 30 days"));
    System.out.println();

    String periodChoice = ConsoleUtils.readLine(sc, " > ").trim();

    int days;
    if ("1".equals(periodChoice)) {
      days = 7;
    } else if ("2".equals(periodChoice)) {
      days = 30;
    } else {
      System.out.println(Ansi.red("Invalid choice"));
      ConsoleUtils.pause(sc);
      return;
    }

    StatisticsService.ProductivityStats stats = statsService.getProductivityStats(
        currentUser.getId(), days, filterType);

    System.out.println();
    System.out.println(Ansi.purple(
        "=== Productivity (last " + days + " days" + (filterType != null ? ", " + filterType : "")
            + ") ==="));
    System.out.println();

    if (stats.totalSessions() == 0) {
      System.out.println(Ansi.yellow("No sessions in this period"));
      ConsoleUtils.pause(sc);
      return;
    }

    System.out.println(Ansi.purple("Sessions:"));
    System.out.println();

    ConsoleTable sessionsTable = new ConsoleTable(
        List.of("ID", "ACTIVITY", "DATE", "PRODUCTIVITY", "SCORE"));
    for (ActivitySession s : stats.sessions()) {
      Activity activity = repos.activities().findById(s.getActivityId()).orElse(null);
      String activityName = activity != null ? activity.getName() : "Unknown";
      String date = s.getStartedAt().toString().substring(0, 10);
      int prod = s.getMetrics().getProductivity();
      sessionsTable.addRow(List.of(
          shortId(s.getId()),
          activityName,
          date,
          String.valueOf(prod),
          String.format("%.2f", s.overallScore())
      ));
    }

    System.out.print(sessionsTable.render());
    System.out.println();

    System.out.println(Ansi.purple("Daily average productivity:"));
    System.out.println();

    var sortedDays = stats.dailyAvgProductivity().entrySet().stream()
        .sorted(Map.Entry.comparingByKey())
        .toList();

    for (var entry : sortedDays) {
      String date = entry.getKey().toString();
      double productivity = entry.getValue();
      String bar = "█".repeat((int) productivity);
      System.out.println(
          Ansi.yellow(date + " | " + String.format("%.1f", productivity) + " " + bar));
    }

    System.out.println();
    ConsoleUtils.pause(sc);
  }

  private UUID findActivityByShortId(User currentUser, String shortId) {
    if (shortId == null || shortId.length() < 5) {
      return null;
    }

    ActivityService service = new ActivityService(repos.activities(), repos.users());
    List<Activity> list = service.listByUserId(currentUser.getId());

    String normalized = shortId.toLowerCase();

    for (Activity a : list) {
      if (shortId(a.getId()).equalsIgnoreCase(normalized)) {
        return a.getId();
      }
    }

    return null;
  }

  private UUID findSessionByShortId(List<ActivitySession> sessions, String shortId) {
    if (shortId == null || shortId.length() < 5) {
      return null;
    }

    String normalized = shortId.toLowerCase();

    for (ActivitySession s : sessions) {
      if (shortId(s.getId()).equalsIgnoreCase(normalized)) {
        return s.getId();
      }
    }

    return null;
  }

  private static boolean askYesNo(Scanner sc) {
    while (true) {
      System.out.print(Ansi.yellow("Add additional notes? (yes/no): "));
      System.out.flush();
      String input = sc.nextLine().trim().toLowerCase();

      if ("y".equals(input) || "yes".equals(input)) {
        return true;
      }
      if ("n".equals(input) || "no".equals(input)) {
        return false;
      }

      System.out.println(Ansi.red("Please type yes or no"));
    }
  }

  private static String shortId(UUID id) {
    return id.toString().substring(0, 5);
  }

  private static String formatDuration(Duration duration) {
    if (duration == null) {
      return "-";
    }
    long totalSeconds = duration.getSeconds();
    long hours = totalSeconds / 3600;
    long minutes = (totalSeconds % 3600) / 60;
    long seconds = totalSeconds % 60;

    if (hours > 0) {
      return String.format("%d:%02d:%02d", hours, minutes, seconds);
    }
    return String.format("%d:%02d", minutes, seconds);
  }
}
