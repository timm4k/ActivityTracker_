package com.activitytracker.dto.session;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

public final class FinishSession {

  private final UUID sessionId;
  private final Instant endedAt;

  private final int mood;
  private final int energy;
  private final int productivity;
  private final int enjoyment;

  private final int stress;
  private final int focus;
  private final int anxiety;
  private final int calmness;

  private final String moodNote;
  private final String bodyState;
  private final String thoughts;
  private final String emotions;
  private final String obstacles;
  private final String helped;
  private final String nextTime;
  private final List<String> emotionTags;

  private final Duration duration;

  public FinishSession(UUID sessionId, Instant endedAt,
      int mood, int energy, int productivity, int enjoyment,
      int stress, int focus, int anxiety, int calmness,
      String moodNote, String bodyState, String thoughts, String emotions,
      String obstacles, String helped, String nextTime, List<String> emotionTags,
      Duration duration) {
    this.sessionId = Objects.requireNonNull(sessionId, "sessionId is required");
    this.endedAt = Objects.requireNonNull(endedAt, "endedAt is required");

    if (mood < 1 || mood > 10) {
      throw new IllegalArgumentException("mood must be between 1 and 10");
    }
    if (energy < 1 || energy > 10) {
      throw new IllegalArgumentException("energy must be between 1 and 10");
    }
    if (productivity < 1 || productivity > 10) {
      throw new IllegalArgumentException("productivity must be between 1 and 10");
    }
    if (enjoyment < 1 || enjoyment > 10) {
      throw new IllegalArgumentException("enjoyment must be between 1 and 10");
    }
    if (stress < 1 || stress > 10) {
      throw new IllegalArgumentException("stress must be between 1 and 10");
    }
    if (focus < 1 || focus > 10) {
      throw new IllegalArgumentException("focus must be between 1 and 10");
    }
    if (anxiety < 1 || anxiety > 10) {
      throw new IllegalArgumentException("anxiety must be between 1 and 10");
    }
    if (calmness < 1 || calmness > 10) {
      throw new IllegalArgumentException("calmness must be between 1 and 10");
    }

    this.mood = mood;
    this.energy = energy;
    this.productivity = productivity;
    this.enjoyment = enjoyment;
    this.stress = stress;
    this.focus = focus;
    this.anxiety = anxiety;
    this.calmness = calmness;

    this.moodNote = moodNote;
    this.bodyState = bodyState;
    this.thoughts = thoughts;
    this.emotions = emotions;
    this.obstacles = obstacles;
    this.helped = helped;
    this.nextTime = nextTime;
    this.emotionTags = emotionTags == null ? List.of() : List.copyOf(emotionTags);

    this.duration = duration;
  }

  public UUID sessionId() {
    return sessionId;
  }

  public Instant endedAt() {
    return endedAt;
  }

  public int mood() {
    return mood;
  }

  public int energy() {
    return energy;
  }

  public int productivity() {
    return productivity;
  }

  public int enjoyment() {
    return enjoyment;
  }

  public int stress() {
    return stress;
  }

  public int focus() {
    return focus;
  }

  public int anxiety() {
    return anxiety;
  }

  public int calmness() {
    return calmness;
  }

  public String moodNote() {
    return moodNote;
  }

  public String bodyState() {
    return bodyState;
  }

  public String thoughts() {
    return thoughts;
  }

  public String emotions() {
    return emotions;
  }

  public String obstacles() {
    return obstacles;
  }

  public String helped() {
    return helped;
  }

  public String nextTime() {
    return nextTime;
  }

  public List<String> emotionTags() {
    return emotionTags;
  }

  public Duration duration() {
    return duration;
  }
}