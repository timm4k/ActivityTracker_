package com.activitytracker.ui;

import com.activitytracker.repository.Repositories;
import com.activitytracker.service.DatabaseSyncService;
import java.util.Properties;
import java.util.Scanner;

public final class DatabaseUI {

  private final Repositories repos;
  private final Scanner sc;

  public DatabaseUI(Repositories repos, Scanner sc) {
    this.repos = repos;
    this.sc = sc;
  }

  public void showMenu() {
    System.out.println(Ansi.purple("\n=== Database Sync ==="));
    System.out.println();
    System.out.println(Ansi.yellow(" ➤ 1. Sync activities to PostgreSQL"));
    System.out.println(Ansi.yellow(" ➤ 2. Check PostgreSQL status"));
    System.out.println(Ansi.yellow(" ➤ 3. Clear PostgreSQL data"));
    System.out.println(Ansi.yellow(" ➤ 0. Back"));
    System.out.println();

    String input = ConsoleUtils.readLine(sc, " > ").trim();

    switch (input) {
      case "1" -> syncActivities();
      case "2" -> checkStatus();
      case "3" -> clearData();
      case "0" -> {
      }
      default -> System.out.println(Ansi.red("Unknown option"));
    }
  }

  private void syncActivities() {
    try {
      DatabaseSyncService syncService = createSyncService();

      if (!syncService.isPostgresAvailable()) {
        System.out.println(Ansi.red("✗ PostgreSQL is not available"));
        System.out.println(Ansi.yellow("Make sure Docker container is running: docker ps"));
        ConsoleUtils.pause(sc);
        return;
      }

      int count = syncService.syncActivitiesToPostgres();
      System.out.println();
      System.out.println(Ansi.green("✓ Synced " + count + " activities to PostgreSQL"));
      System.out.println(Ansi.yellow("You can now view them in DataGrip"));
      System.out.println();
      ConsoleUtils.pause(sc);

    } catch (Exception ex) {
      System.out.println(Ansi.red("✗ Sync failed: " + ex.getMessage()));
      ConsoleUtils.pause(sc);
    }
  }

  private void checkStatus() {
    try {
      DatabaseSyncService syncService = createSyncService();

      System.out.println(Ansi.yellow("Testing connection"));

      if (syncService.isPostgresAvailable()) {
        System.out.println();
        System.out.println(Ansi.green("✓ PostgreSQL is available"));
        System.out.println(Ansi.yellow("Host: localhost:5432"));
        System.out.println(Ansi.yellow("Database: activitytracker"));
        System.out.println();
      } else {
        System.out.println();
        System.out.println(Ansi.red("✗ PostgreSQL is not available"));
        System.out.println(Ansi.yellow("Start it with: docker-compose up -d"));
        System.out.println();
      }
      ConsoleUtils.pause(sc);

    } catch (Exception ex) {
      System.out.println(Ansi.red("✗ Check failed: " + ex.getMessage()));
      ConsoleUtils.pause(sc);
    }
  }

  private void clearData() {
    String confirm = ConsoleUtils.readLine(sc,
        "Are you sure? This will delete all data from PostgreSQL (yes/no): ").trim().toLowerCase();

    if (!"yes".equals(confirm)) {
      System.out.println(Ansi.yellow("Cancelled"));
      ConsoleUtils.pause(sc);
      return;
    }

    try {
      DatabaseSyncService syncService = createSyncService();
      syncService.clearPostgresActivities();
      System.out.println();
      System.out.println(Ansi.green("✓ PostgreSQL data cleared"));
      System.out.println();
      ConsoleUtils.pause(sc);

    } catch (Exception ex) {
      System.out.println(Ansi.red("✗ Clear failed: " + ex.getMessage()));
      ConsoleUtils.pause(sc);
    }
  }

  private DatabaseSyncService createSyncService() {
    Properties props = loadProperties();

    String host = props.getProperty("db.host", "localhost");
    int port = Integer.parseInt(props.getProperty("db.port", "5432"));
    String dbName = props.getProperty("db.name", "activitytracker");
    String user = props.getProperty("db.user", "postgres");
    String password = props.getProperty("db.password", "");

    return new DatabaseSyncService(repos.activities(), host, port, dbName, user, password);
  }

  private Properties loadProperties() {
    Properties props = new Properties();
    try (var in = getClass().getClassLoader().getResourceAsStream("app.properties")) {
      if (in != null) {
        props.load(in);
      }
    } catch (Exception ex) {
      System.out.println(Ansi.red("Failed to load app.properties: " + ex.getMessage()));
    }
    return props;
  }
}
