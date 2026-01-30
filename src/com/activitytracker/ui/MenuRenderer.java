package com.activitytracker.ui;

import com.activitytracker.domain.user.User;

public final class MenuRenderer {

  private MenuRenderer() {
  }

  public static void printGuestMenu() {
    System.out.println(Ansi.purple("~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~"));
    System.out.println(Ansi.purple("              ACTIVITYTRACKER"));
    System.out.println(Ansi.purple("~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~"));
    System.out.println();
    System.out.println(Ansi.yellow(" ➤ 1. Sign up"));
    System.out.println(Ansi.yellow(" ➤ 2. Verify email"));
    System.out.println(Ansi.yellow(" ➤ 3. Log in"));
    System.out.println(Ansi.yellow(" ➤ 0. Exit"));
    System.out.println();
  }

  public static void printLoggedInMenu(User user) {
    System.out.println(Ansi.purple("~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~"));
    System.out.println(Ansi.purple("               ACTIVITYTRACKER"));
    System.out.println(Ansi.purple("~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~~"));
    System.out.println(Ansi.yellow("User: " + user.getEffectiveDisplayName()));
    System.out.println();
    System.out.println(Ansi.purple("ACTIVITIES"));
    System.out.println(Ansi.yellow(" ➤ 1. Create activity"));
    System.out.println(Ansi.yellow(" ➤ 2. List my activities"));
    System.out.println(Ansi.yellow(" ➤ 3. Edit activity"));
    System.out.println(Ansi.yellow(" ➤ 4. Delete activity"));
    System.out.println();
    System.out.println(Ansi.purple("SESSIONS"));
    System.out.println(Ansi.yellow(" ➤ 5. Start session"));
    System.out.println(Ansi.yellow(" ➤ 6. Finish session"));
    System.out.println(Ansi.yellow(" ➤ 7. My sessions history"));
    System.out.println();
    System.out.println(Ansi.purple("ANALYTICS"));
    System.out.println(Ansi.yellow(" ➤ 8. Statistics"));
    System.out.println(Ansi.yellow(" ➤ 9. Track productivity"));
    System.out.println();
    System.out.println(Ansi.purple("REPORTS"));
    System.out.println(Ansi.yellow(" ➤ 10. Export PDF reports"));
    System.out.println();
    System.out.println(Ansi.purple("ACCOUNT"));
    System.out.println(Ansi.yellow(" ➤ 11. Edit profile"));
    System.out.println(Ansi.yellow(" ➤ 12. Database sync"));
    System.out.println(Ansi.yellow(" ➤ 13. Log out"));
    System.out.println(Ansi.yellow(" ➤ 0. Exit"));
    System.out.println();
  }
}