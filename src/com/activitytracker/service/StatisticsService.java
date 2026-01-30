package com.activitytracker.service;

import com.activitytracker.domain.activity.Activity;
import com.activitytracker.domain.activity.ActivityType;
import com.activitytracker.domain.session.ActivitySession;
import com.activitytracker.repository.Repository;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

public final class StatisticsService {

  private final Repository<ActivitySession> sessions;
  private final Repository<Activity> activities;

  public StatisticsService(
      Repository<ActivitySession> sessions,
      Repository<Activity> activities
  ) {
    this.sessions = Objects.requireNonNull(sessions);
    this.activities = Objects.requireNonNull(activities);
  }

  public UserStatistics getUserStatistics(UUID userId, ActivityType filterType) {
    List<ActivitySession> userSessions = sessions.findWhere(s -> {
      if (!s.getUserId().equals(userId) || !s.isFinished()) {
        return false;
      }

      if (filterType == null) {
        return true;
      }

      return activities.findById(s.getActivityId())
          .map(a -> a.getType() == filterType)
          .orElse(false);
    });

    if (userSessions.isEmpty()) {
      return new UserStatistics(
          userSessions,
          0,
          0.0,
          0.0,
          0.0,
          Map.of(),
          Duration.ZERO,
          Duration.ZERO
      );
    }

    int totalSessions = userSessions.size();

    double sumScore = 0;
    double maxScore = 0;
    double minScore = 10;

    long totalSeconds = 0;

    Map<ActivityType, Integer> typeCount = new HashMap<>();

    for (ActivitySession session : userSessions) {
      double score = session.overallScore();
      sumScore += score;
      maxScore = Math.max(maxScore, score);
      minScore = Math.min(minScore, score);

      if (session.getDuration() != null) {
        totalSeconds += session.getDuration().getSeconds();
      }

      activities.findById(session.getActivityId())
          .ifPresent(a -> typeCount.merge(a.getType(), 1, Integer::sum));
    }

    double avgScore = sumScore / totalSessions;
    Duration totalTime = Duration.ofSeconds(totalSeconds);
    Duration avgTime = Duration.ofSeconds(totalSeconds / totalSessions);

    return new UserStatistics(
        userSessions,
        totalSessions,
        avgScore,
        maxScore,
        minScore,
        typeCount,
        totalTime,
        avgTime
    );
  }

  public ProductivityStats getProductivityStats(
      UUID userId,
      int lastDays,
      ActivityType filterType
  ) {
    Instant cutoff = Instant.now().minus(Duration.ofDays(lastDays));

    List<ActivitySession> recentSessions = sessions.findWhere(s -> {
      if (!s.getUserId().equals(userId)
          || !s.isFinished()
          || !s.getStartedAt().isAfter(cutoff)) {
        return false;
      }

      if (filterType == null) {
        return true;
      }

      return activities.findById(s.getActivityId())
          .map(a -> a.getType() == filterType)
          .orElse(false);
    });

    Map<LocalDate, Double> dailyProductivity = new HashMap<>();
    Map<LocalDate, Integer> dailyCount = new HashMap<>();

    for (ActivitySession session : recentSessions) {
      LocalDate date = session.getStartedAt()
          .atZone(ZoneId.systemDefault())
          .toLocalDate();

      int productivity = session.getMetrics().getProductivity();

      dailyProductivity.merge(date, (double) productivity, Double::sum);
      dailyCount.merge(date, 1, Integer::sum);
    }

    Map<LocalDate, Double> avgDailyProductivity = new HashMap<>();
    for (Map.Entry<LocalDate, Double> entry : dailyProductivity.entrySet()) {
      LocalDate date = entry.getKey();
      double sum = entry.getValue();
      int count = dailyCount.get(date);
      avgDailyProductivity.put(date, sum / count);
    }

    return new ProductivityStats(
        recentSessions,
        avgDailyProductivity,
        recentSessions.size()
    );
  }

  public record UserStatistics(
      List<ActivitySession> sessions,
      int totalSessions,
      double avgScore,
      double maxScore,
      double minScore,
      Map<ActivityType, Integer> sessionsByType,
      Duration totalTime,
      Duration avgTime
  ) {

  }

  public record ProductivityStats(
      List<ActivitySession> sessions,
      Map<LocalDate, Double> dailyAvgProductivity,
      int totalSessions
  ) {

  }
}
