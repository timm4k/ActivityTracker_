package com.activitytracker.repository;

import com.activitytracker.domain.activity.Activity;
import com.activitytracker.domain.auth.EmailVerificationToken;
import com.activitytracker.domain.session.ActivitySession;
import com.activitytracker.domain.user.User;
import com.activitytracker.email.ConsoleEmailService;
import com.activitytracker.email.EmailService;
import com.activitytracker.email.SmtpEmailService;
import com.activitytracker.exception.ValidationException;
import com.google.gson.reflect.TypeToken;
import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Type;
import java.nio.file.Path;
import java.util.List;
import java.util.Properties;

public final class Repositories {

  private static final Path DB_DIR = Path.of("data", "db");

  private final Repository<User> users;
  private final Repository<Activity> activities;
  private final Repository<ActivitySession> sessions;
  private final Repository<EmailVerificationToken> tokens;

  private final JsonFileRepository<Activity> activitiesImpl;

  private final EmailService emailService;

  public Repositories(boolean autoPersist) {
    Type usersType = new TypeToken<List<User>>() {
    }.getType();
    Type activitiesType = new TypeToken<List<Activity>>() {
    }.getType();
    Type sessionsType = new TypeToken<List<ActivitySession>>() {
    }.getType();
    Type tokensType = new TypeToken<List<EmailVerificationToken>>() {
    }.getType();

    users = new JsonFileRepository<>(
        DB_DIR.resolve("users.json"),
        usersType,
        User::getId,
        autoPersist
    );

    activitiesImpl = new JsonFileRepository<>(
        DB_DIR.resolve("activities.json"),
        activitiesType,
        Activity::getId,
        autoPersist
    );

    sessions = new JsonFileRepository<>(
        DB_DIR.resolve("sessions.json"),
        sessionsType,
        ActivitySession::getId,
        autoPersist
    );

    tokens = new JsonFileRepository<>(
        DB_DIR.resolve("email_tokens.json"),
        tokensType,
        EmailVerificationToken::getId,
        autoPersist
    );

    activities = activitiesImpl;
    emailService = buildEmailService();
  }

  public Repository<User> users() {
    return users;
  }

  public Repository<Activity> activities() {
    return activities;
  }

  public Repository<ActivitySession> sessions() {
    return sessions;
  }

  public Repository<EmailVerificationToken> tokens() {
    return tokens;
  }

  public EmailService emailService() {
    return emailService;
  }

  public void flushAll() {
    if (users instanceof JsonFileRepository) {
      ((JsonFileRepository<User>) users).flush();
    }
    if (activitiesImpl != null) {
      activitiesImpl.flush();
    }
    if (sessions instanceof JsonFileRepository) {
      ((JsonFileRepository<ActivitySession>) sessions).flush();
    }
    if (tokens instanceof JsonFileRepository) {
      ((JsonFileRepository<EmailVerificationToken>) tokens).flush();
    }
  }

  private static EmailService buildEmailService() {
    String mode = System.getProperty("activitytracker.email.mode", "smtp").trim().toLowerCase();

    if ("console".equals(mode)) {
      return new ConsoleEmailService();
    }

    if ("smtp".equals(mode)) {
      return buildSmtpEmailService();
    }

    throw new ValidationException("Unknown email mode: " + mode);
  }

  private static EmailService buildSmtpEmailService() {
    Properties props = loadProperties();

    String host = props.getProperty("smtp.host");
    String portStr = props.getProperty("smtp.port", "587");
    String username = props.getProperty("smtp.username");
    String password = props.getProperty("smtp.password");
    String startTlsStr = props.getProperty("smtp.starttls", "true");
    String fromName = props.getProperty("smtp.from.name", "ActivityTracker");

    int port;
    try {
      port = Integer.parseInt(portStr);
    } catch (NumberFormatException ex) {
      throw new ValidationException("Invalid smtp.port: " + portStr);
    }

    boolean startTls = Boolean.parseBoolean(startTlsStr);

    return new SmtpEmailService(host, port, username, password, startTls, fromName);
  }

  private static Properties loadProperties() {
    Properties props = new Properties();
    try (InputStream in = Repositories.class.getClassLoader()
        .getResourceAsStream("app.properties")) {
      if (in == null) {
        throw new ValidationException("app.properties not found in resources");
      }
      props.load(in);
    } catch (IOException ex) {
      throw new ValidationException("Failed to load app.properties", ex);
    }
    return props;
  }
}