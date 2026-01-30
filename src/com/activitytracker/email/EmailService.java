package com.activitytracker.email;

public interface EmailService {

  void send(String to, String subject, String body);

  default void sendHtml(String to, String subject, String html, String textFallback) {
    send(to, subject, textFallback);
  }
}
