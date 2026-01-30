package com.activitytracker.ui;

import com.activitytracker.domain.session.ActivitySession;
import com.activitytracker.domain.user.User;
import com.activitytracker.repository.Repositories;
import com.activitytracker.service.PdfReportService;
import com.activitytracker.service.SessionService;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Scanner;
import java.util.Set;
import java.util.UUID;

public final class ReportUI {

  private final Repositories repos;
  private final Scanner sc;

  private static final Path REPORT_DIR = Paths.get("src", "com", "activitytracker", "report");

  public ReportUI(Repositories repos, Scanner sc) {
    this.repos = repos;
    this.sc = sc;
  }

  public void showMenu(User currentUser) {
    System.out.println(Ansi.purple("\n=== PDF Reports ==="));
    System.out.println();
    System.out.println(Ansi.yellow(" ➤ 1. Export session report"));
    System.out.println(Ansi.yellow(" ➤ 2. Export statistics report"));
    System.out.println(Ansi.yellow(" ➤ 0. Back"));
    System.out.println();

    String input = ConsoleUtils.readLine(sc, " > ").trim();

    switch (input) {
      case "1" -> exportSessionReport(currentUser);
      case "2" -> exportStatisticsReport(currentUser);
      case "0" -> {
      }
      default -> System.out.println(Ansi.red("Unknown option"));
    }
  }

  private void exportSessionReport(User currentUser) {
    SessionService sessionService = new SessionService(repos.sessions(), repos.activities());

    List<ActivitySession> finishedSessions = sessionService.listByUserId(currentUser.getId())
        .stream()
        .filter(ActivitySession::isFinished)
        .toList();

    System.out.println(Ansi.purple("\n=== Export Session Report ==="));
    System.out.println();

    if (finishedSessions.isEmpty()) {
      System.out.println(Ansi.yellow("No completed sessions found"));
      ConsoleUtils.pause(sc);
      return;
    }

    ConsoleTable table = new ConsoleTable(List.of("ID", "ACTIVITY", "DATE", "SCORE"));
    for (ActivitySession s : finishedSessions) {
      var activity = repos.activities().findById(s.getActivityId()).orElse(null);
      String activityName = activity != null ? activity.getName() : "Unknown";
      table.addRow(List.of(
          shortId(s.getId()),
          activityName,
          s.getStartedAt().toString().substring(0, 10),
          String.format("%.2f", s.overallScore())
      ));
    }

    System.out.print(table.render());
    System.out.println();

    List<ActivitySession> selected = new ArrayList<>();
    Set<UUID> selectedIds = new HashSet<>();

    while (true) {
      String idStr = ConsoleUtils.readLine(sc, "Session ID (5 chars): ").trim();
      UUID sessionId = findSessionByShortId(finishedSessions, idStr);

      if (sessionId == null) {
        System.out.println(Ansi.red("✗ Session not found with ID: " + idStr));
      } else if (selectedIds.contains(sessionId)) {
        System.out.println(Ansi.yellow("Already selected: " + idStr));
      } else {
        ActivitySession session = finishedSessions.stream()
            .filter(s -> s.getId().equals(sessionId))
            .findFirst()
            .orElse(null);

        if (session == null) {
          System.out.println(Ansi.red("✗ Session not found"));
        } else {
          selected.add(session);
          selectedIds.add(session.getId());
          System.out.println(Ansi.green("✓ Added: " + shortId(session.getId())));
        }
      }

      Boolean more = readYesNo(sc);
      if (more == null) {
        continue;
      }
      if (!more) {
        break;
      }
    }

    if (selected.isEmpty()) {
      System.out.println(Ansi.yellow("No sessions selected"));
      ConsoleUtils.pause(sc);
      return;
    }

    try {
      Files.createDirectories(REPORT_DIR);

      String timestamp = DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss")
          .format(LocalDateTime.now());

      String filename = selected.size() == 1
          ? "session_report_" + timestamp + ".pdf"
          : "session_report_multi_" + timestamp + ".pdf";

      Path outputPath = REPORT_DIR.resolve(filename);

      PdfReportService pdfService = new PdfReportService(repos.activities());

      if (selected.size() == 1) {
        pdfService.generateSessionReport(selected.getFirst(), currentUser, outputPath);
      } else {
        pdfService.generateMultiSessionReport(selected, currentUser, outputPath);
      }

      System.out.println();
      System.out.println(Ansi.green("✓ Report generated successfully"));
      System.out.println(Ansi.yellow("File: " + outputPath.toAbsolutePath()));
      System.out.println();
      ConsoleUtils.pause(sc);

    } catch (Exception ex) {
      System.out.println(Ansi.red("✗ Failed to generate report: " + ex.getMessage()));
      ConsoleUtils.pause(sc);
    }
  }

  private void exportStatisticsReport(User currentUser) {
    SessionService sessionService = new SessionService(repos.sessions(), repos.activities());
    List<ActivitySession> sessions = sessionService.listByUserId(currentUser.getId())
        .stream()
        .filter(ActivitySession::isFinished)
        .toList();

    System.out.println(Ansi.purple("\n=== Export Statistics Report ==="));
    System.out.println();

    if (sessions.isEmpty()) {
      System.out.println(Ansi.yellow("No completed sessions found"));
      ConsoleUtils.pause(sc);
      return;
    }

    try {
      Files.createDirectories(REPORT_DIR);

      String timestamp = DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss")
          .format(LocalDateTime.now());
      String filename = "statistics_report_" + timestamp + ".pdf";
      Path outputPath = REPORT_DIR.resolve(filename);

      PdfReportService pdfService = new PdfReportService(repos.activities());
      pdfService.generateStatisticsReport(currentUser, sessions, outputPath);

      System.out.println();
      System.out.println(Ansi.green("✓ Report generated successfully"));
      System.out.println(Ansi.yellow("File: " + outputPath.toAbsolutePath()));
      System.out.println();
      ConsoleUtils.pause(sc);

    } catch (Exception ex) {
      System.out.println(Ansi.red("✗ Failed to generate report: " + ex.getMessage()));
      ConsoleUtils.pause(sc);
    }
  }

  private static Boolean readYesNo(Scanner sc) {
    while (true) {
      String input = ConsoleUtils.readLine(sc, "More? (yes/no): ");
      if (input == null) {
        return null;
      }

      String s = input.trim().toLowerCase();
      if (s.equals("y") || s.equals("yes")) {
        return true;
      }
      if (s.equals("n") || s.equals("no")) {
        return false;
      }

      System.out.println(Ansi.red("Please enter yes/no (y/n)"));
    }
  }

  private UUID findSessionByShortId(List<ActivitySession> sessions, String shortId) {
    if (shortId == null) {
      return null;
    }

    String normalized = shortId.trim();
    if (normalized.length() < 5) {
      return null;
    }

    for (ActivitySession s : sessions) {
      if (shortId(s.getId()).equalsIgnoreCase(normalized)) {
        return s.getId();
      }
    }

    return null;
  }

  private static String shortId(UUID id) {
    return id.toString().substring(0, 5);
  }
}
