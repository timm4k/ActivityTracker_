package com.activitytracker.email;

import java.time.Instant;

public final class ConsoleEmailService implements EmailService {

  @Override
  public void send(String to, String subject, String body) {
    System.out.println("----- EMAIL (TEXT) -----");
    System.out.println("time: " + Instant.now());
    System.out.println("to: " + to);
    System.out.println("subject: " + subject);
    System.out.println();
    System.out.println(body);
    System.out.println("------------------------");
  }

  @Override
  public void sendHtml(String to, String subject, String html, String textFallback) {
    System.out.println("----- EMAIL (HTML) -----");
    System.out.println("time: " + Instant.now());
    System.out.println("to: " + to);
    System.out.println("subject: " + subject);
    System.out.println();
    System.out.println(html);
    System.out.println("------------------------");

    if (textFallback != null && !textFallback.isBlank()) {
      send(to, subject, textFallback);
    }
  }
}
