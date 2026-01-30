package com.activitytracker.domain.session;

import com.activitytracker.validation.Validators;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public final class SessionMetrics {

  private static final int MAX_TAGS = 20;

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

  public SessionMetrics(
      int mood,
      int energy,
      int productivity,
      int enjoyment,
      int stress,
      int focus,
      int anxiety,
      int calmness,
      String moodNote,
      String bodyState,
      String thoughts,
      String emotions,
      String obstacles,
      String helped,
      String nextTime,
      List<String> emotionTags
  ) {
    this.mood = Validators.range(mood, 1, 10, "mood");
    this.energy = Validators.range(energy, 1, 10, "energy");
    this.productivity = Validators.range(productivity, 1, 10, "productivity");
    this.enjoyment = Validators.range(enjoyment, 1, 10, "enjoyment");

    this.stress = Validators.range(stress, 1, 10, "stress");
    this.focus = Validators.range(focus, 1, 10, "focus");
    this.anxiety = Validators.range(anxiety, 1, 10, "anxiety");
    this.calmness = Validators.range(calmness, 1, 10, "calmness");

    this.moodNote = normalizeText(moodNote);
    this.bodyState = normalizeText(bodyState);
    this.thoughts = normalizeText(thoughts);
    this.emotions = normalizeText(emotions);
    this.obstacles = normalizeText(obstacles);
    this.helped = normalizeText(helped);
    this.nextTime = normalizeText(nextTime);

    this.emotionTags = normalizeTags(emotionTags);
  }

  public int getMood() {
    return mood;
  }

  public int getEnergy() {
    return energy;
  }

  public int getProductivity() {
    return productivity;
  }

  public int getEnjoyment() {
    return enjoyment;
  }

  public int getStress() {
    return stress;
  }

  public int getFocus() {
    return focus;
  }

  public int getAnxiety() {
    return anxiety;
  }

  public int getCalmness() {
    return calmness;
  }

  public String getMoodNote() {
    return moodNote;
  }

  public String getBodyState() {
    return bodyState;
  }

  public String getThoughts() {
    return thoughts;
  }

  public String getEmotions() {
    return emotions;
  }

  public String getObstacles() {
    return obstacles;
  }

  public String getHelped() {
    return helped;
  }

  public String getNextTime() {
    return nextTime;
  }

  public List<String> getEmotionTags() {
    return List.copyOf(emotionTags);
  }

  public double overallScore() {
    return (mood + energy + productivity + enjoyment + focus + calmness) / 6.0;
  }

  private static String normalizeText(String value) {
    if (value == null) {
      return null;
    }
    String t = value.trim();
    return t.isEmpty() ? null : t;
  }

  private static List<String> normalizeTags(List<String> input) {
    if (input == null) {
      return List.of();
    }

    Set<String> seen = new HashSet<>();
    List<String> out = new ArrayList<>();

    for (String tag : input) {
      if (tag == null) {
        continue;
      }
      String t = tag.trim().toLowerCase();
      if (t.isEmpty()) {
        continue;
      }
      if (t.length() > 32) {
        continue;
      }
      if (seen.add(t)) {
        out.add(t);
      }
      if (out.size() >= MAX_TAGS) {
        break;
      }
    }

    return List.copyOf(out);
  }
}
