package com.activitytracker.ui;

import java.io.IOException;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

public final class ConsoleUtils {

  private ConsoleUtils() {
  }

  public static void clearScreen() {
    try {
      String os = System.getProperty("os.name").toLowerCase();

      if (os.contains("win")) {
        new ProcessBuilder("cmd", "/c", "cls").inheritIO().start().waitFor();
      } else {
        System.out.print("\033[H\033[2J");
        System.out.flush();
      }
    } catch (IOException | InterruptedException ex) {
      for (int i = 0; i < 50; i++) {
        System.out.println();
      }
    }
  }

  public static String readLine(Scanner sc, String prompt) {
    System.out.print(Ansi.blue(prompt));
    System.out.flush();
    return sc.nextLine();
  }

  public static String readLineOptional(Scanner sc, String prompt) {
    System.out.print(Ansi.blue(prompt + " (press Enter to skip): "));
    System.out.flush();
    String v = sc.nextLine();
    String t = v == null ? "" : v.trim();
    return t.isEmpty() ? null : t;
  }

  public static int readInt(Scanner sc, String prompt, int min, int max) {
    while (true) {
      System.out.print(Ansi.blue(prompt));
      System.out.flush();
      String raw = sc.nextLine().trim();

      int value;
      try {
        value = Integer.parseInt(raw);
      } catch (NumberFormatException ex) {
        System.out.println(Ansi.red("Invalid number format"));
        continue;
      }

      if (value < min || value > max) {
        System.out.println(Ansi.red("Value must be between " + min + " and " + max));
        continue;
      }

      return value;
    }
  }

  public static Duration readDuration(Scanner sc, String prompt) {
    while (true) {
      System.out.print(Ansi.blue(prompt));
      System.out.flush();
      String raw = sc.nextLine().trim();

      if (!raw.matches("\\d{1,3}:\\d{2}")) {
        System.out.println(Ansi.red("Invalid format. Use MM:SS (e.g., 05:30 or 120:45)"));
        continue;
      }

      String[] parts = raw.split(":");
      int minutes = Integer.parseInt(parts[0]);
      int seconds = Integer.parseInt(parts[1]);

      if (seconds >= 60) {
        System.out.println(Ansi.red("Seconds must be less than 60"));
        continue;
      }

      long totalSeconds = minutes * 60L + seconds;

      if (totalSeconds < 1) {
        System.out.println(Ansi.red("Duration must be at least 1 second"));
        continue;
      }

      return Duration.ofSeconds(totalSeconds);
    }
  }

  public static List<String> readTags(Scanner sc, String prompt) {
    System.out.print(Ansi.blue(prompt));
    System.out.flush();
    String raw = sc.nextLine();
    if (raw == null) {
      return List.of();
    }
    String t = raw.trim();
    if (t.isEmpty()) {
      return List.of();
    }
    String[] parts = t.split(",");
    List<String> out = new ArrayList<>();
    for (String p : parts) {
      if (p == null) {
        continue;
      }
      String x = p.trim();
      if (!x.isEmpty()) {
        out.add(x);
      }
    }
    return out;
  }

  public static boolean shouldExit(Scanner sc) {
    while (true) {
      System.out.print(Ansi.yellow("Retry? (y/n): "));
      System.out.flush();
      String v = sc.nextLine().trim().toLowerCase();
      if ("y".equals(v) || "yes".equals(v)) {
        return false;
      }
      if ("n".equals(v) || "no".equals(v)) {
        return true;
      }
      System.out.println(Ansi.red("Please type 'y' or 'n'"));
    }
  }

  public static void pause(Scanner sc) {
    System.out.println();
    System.out.print(Ansi.yellow("Press Enter to continue..."));
    System.out.flush();
    sc.nextLine();
  }
}
