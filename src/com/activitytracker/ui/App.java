package com.activitytracker.ui;

import com.activitytracker.domain.user.User;
import com.activitytracker.repository.Repositories;
import java.util.Scanner;
import java.util.logging.Level;
import java.util.logging.Logger;

public class App {

  private final Repositories repos;
  private final Scanner sc;

  private final AuthUI authUI;
  private final ActivityUI activityUI;
  private final SessionUI sessionUI;
  private final ProfileUI profileUI;
  private final DatabaseUI databaseUI;
  private final ReportUI reportUI;

  private User currentUser;

  public App() {
    Logger.getLogger("org.apache.pdfbox").setLevel(Level.SEVERE);

    this.repos = new Repositories(false);
    this.sc = new Scanner(System.in);

    this.authUI = new AuthUI(repos, sc);
    this.activityUI = new ActivityUI(repos, sc);
    this.sessionUI = new SessionUI(repos, sc);
    this.profileUI = new ProfileUI(repos, sc);
    this.databaseUI = new DatabaseUI(repos, sc);
    this.reportUI = new ReportUI(repos, sc);

    this.currentUser = null;
  }

  public void run() {
    while (true) {
      if (currentUser == null) {
        if (!runGuestMode()) {
          break;
        }
      } else {
        if (!runLoggedInMode()) {
          break;
        }
      }
    }

    System.out.println(Ansi.purple("Bye bye ^^"));
    sc.close();
  }

  private boolean runGuestMode() {
    MenuRenderer.printGuestMenu();

    String input = ConsoleUtils.readLine(sc, " > ").trim();

    switch (input) {
      case "1" -> authUI.signUp();
      case "2" -> authUI.verifyEmail();
      case "3" -> currentUser = authUI.logIn();
      case "0" -> {
        return false;
      }
      default -> System.out.println(Ansi.red("Unknown option"));
    }

    return true;
  }

  private boolean runLoggedInMode() {
    MenuRenderer.printLoggedInMenu(currentUser);

    String input = ConsoleUtils.readLine(sc, " > ").trim();

    switch (input) {
      case "1" -> activityUI.createActivity(currentUser);
      case "2" -> activityUI.listMyActivities(currentUser);
      case "3" -> activityUI.editActivity(currentUser);
      case "4" -> activityUI.deleteActivity(currentUser);

      case "5" -> sessionUI.startSession(currentUser);
      case "6" -> sessionUI.finishSession(currentUser);
      case "7" -> sessionUI.listMySessions(currentUser);

      case "8" -> sessionUI.showStatistics(currentUser);
      case "9" -> sessionUI.trackProductivity(currentUser);

      case "10" -> reportUI.showMenu(currentUser);

      case "11" -> {
        User updated = profileUI.editProfile(currentUser);
        if (updated != null) {
          currentUser = updated;
        }
      }
      case "12" -> databaseUI.showMenu();
      case "13" -> {
        System.out.println(Ansi.green("✓ Logged out successfully"));
        ConsoleUtils.pause(sc);
        ConsoleUtils.clearScreen();
        currentUser = null;
      }
      case "0" -> {
        return false;
      }
      default -> System.out.println(Ansi.red("Unknown option"));
    }

    return true;
  }
}
