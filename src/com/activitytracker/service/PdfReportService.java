package com.activitytracker.service;

import com.activitytracker.domain.activity.Activity;
import com.activitytracker.domain.session.ActivitySession;
import com.activitytracker.domain.user.User;
import com.activitytracker.repository.Repository;
import java.io.IOException;
import java.nio.file.Path;
import java.time.Duration;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Objects;
import org.apache.pdfbox.pdmodel.PDDocument;
import org.apache.pdfbox.pdmodel.PDPage;
import org.apache.pdfbox.pdmodel.PDPageContentStream;
import org.apache.pdfbox.pdmodel.common.PDRectangle;
import org.apache.pdfbox.pdmodel.font.PDType1Font;

public final class PdfReportService {

  private final Repository<Activity> activities;

  public PdfReportService(Repository<Activity> activities) {
    this.activities = Objects.requireNonNull(activities);
  }

  public void generateSessionReport(ActivitySession session, User user, Path outputPath)
      throws IOException {
    try (PDDocument document = new PDDocument()) {
      PDPage page = new PDPage(PDRectangle.A4);
      document.addPage(page);
      writeSessionPage(document, page, session, user);
      document.save(outputPath.toFile());
    }
  }

  public void generateMultiSessionReport(List<ActivitySession> sessions, User user, Path outputPath)
      throws IOException {
    try (PDDocument document = new PDDocument()) {
      for (ActivitySession s : sessions) {
        PDPage page = new PDPage(PDRectangle.A4);
        document.addPage(page);
        writeSessionPage(document, page, s, user);
      }
      document.save(outputPath.toFile());
    }
  }

  private void writeSessionPage(PDDocument document, PDPage page, ActivitySession session,
      User user)
      throws IOException {
    Activity activity = activities.findById(session.getActivityId()).orElse(null);
    String activityName = activity != null ? activity.getName() : "Unknown";

    try (PDPageContentStream content = new PDPageContentStream(document, page)) {
      float margin = 50;
      float yPosition = page.getMediaBox().getHeight() - margin;
      float leading = 20;

      content.setFont(PDType1Font.HELVETICA_BOLD, 18);
      content.beginText();
      content.newLineAtOffset(margin, yPosition);
      content.showText("SESSION REPORT");
      content.endText();
      yPosition -= leading * 2;

      content.setFont(PDType1Font.HELVETICA, 12);
      content.beginText();
      content.newLineAtOffset(margin, yPosition);
      content.showText("User: " + user.getEffectiveDisplayName());
      content.endText();
      yPosition -= leading;

      content.beginText();
      content.newLineAtOffset(margin, yPosition);
      content.showText("Activity: " + activityName);
      content.endText();
      yPosition -= leading;

      content.beginText();
      content.newLineAtOffset(margin, yPosition);
      content.showText("Date: " + session.getStartedAt().toString().substring(0, 10));
      content.endText();
      yPosition -= leading * 2;

      content.setFont(PDType1Font.HELVETICA_BOLD, 14);
      content.beginText();
      content.newLineAtOffset(margin, yPosition);
      content.showText("METRICS");
      content.endText();
      yPosition -= leading * 1.5f;

      content.setFont(PDType1Font.HELVETICA, 11);

      String[] metrics = {
          "Overall Score: " + String.format("%.2f", session.overallScore()),
          "Duration: " + formatDuration(session.getDuration()),
          "",
          "Mood: " + session.getMetrics().getMood() + "/10",
          "Energy: " + session.getMetrics().getEnergy() + "/10",
          "Productivity: " + session.getMetrics().getProductivity() + "/10",
          "Enjoyment: " + session.getMetrics().getEnjoyment() + "/10",
          "",
          "Stress: " + session.getMetrics().getStress() + "/10",
          "Focus: " + session.getMetrics().getFocus() + "/10",
          "Anxiety: " + session.getMetrics().getAnxiety() + "/10",
          "Calmness: " + session.getMetrics().getCalmness() + "/10"
      };

      for (String metric : metrics) {
        content.beginText();
        content.newLineAtOffset(margin, yPosition);
        content.showText(metric);
        content.endText();
        yPosition -= leading;
      }

      boolean hasNotes =
          session.getMetrics().getMoodNote() != null
              || session.getMetrics().getBodyState() != null
              || session.getMetrics().getThoughts() != null
              || session.getMetrics().getEmotions() != null
              || session.getMetrics().getObstacles() != null
              || session.getMetrics().getHelped() != null
              || session.getMetrics().getNextTime() != null;

      if (hasNotes) {
        yPosition -= leading;
        content.setFont(PDType1Font.HELVETICA_BOLD, 14);
        content.beginText();
        content.newLineAtOffset(margin, yPosition);
        content.showText("NOTES");
        content.endText();
        yPosition -= leading * 1.5f;

        content.setFont(PDType1Font.HELVETICA, 11);

        if (session.getMetrics().getMoodNote() != null) {
          content.beginText();
          content.newLineAtOffset(margin, yPosition);
          content.showText("Mood: " + session.getMetrics().getMoodNote());
          content.endText();
          yPosition -= leading;
        }

        if (session.getMetrics().getBodyState() != null) {
          content.beginText();
          content.newLineAtOffset(margin, yPosition);
          content.showText("Body: " + session.getMetrics().getBodyState());
          content.endText();
          yPosition -= leading;
        }

        if (session.getMetrics().getThoughts() != null) {
          content.beginText();
          content.newLineAtOffset(margin, yPosition);
          content.showText("Thoughts: " + session.getMetrics().getThoughts());
          content.endText();
          yPosition -= leading;
        }

        if (session.getMetrics().getEmotions() != null) {
          content.beginText();
          content.newLineAtOffset(margin, yPosition);
          content.showText("Emotions: " + session.getMetrics().getEmotions());
          content.endText();
          yPosition -= leading;
        }

        if (session.getMetrics().getObstacles() != null) {
          content.beginText();
          content.newLineAtOffset(margin, yPosition);
          content.showText("Obstacles: " + session.getMetrics().getObstacles());
          content.endText();
          yPosition -= leading;
        }

        if (session.getMetrics().getHelped() != null) {
          content.beginText();
          content.newLineAtOffset(margin, yPosition);
          content.showText("Helped: " + session.getMetrics().getHelped());
          content.endText();
          yPosition -= leading;
        }

        if (session.getMetrics().getNextTime() != null) {
          content.beginText();
          content.newLineAtOffset(margin, yPosition);
          content.showText("Next time: " + session.getMetrics().getNextTime());
          content.endText();
          yPosition -= leading;
        }
      }

      if (!session.getMetrics().getEmotionTags().isEmpty()) {
        yPosition -= leading;
        content.setFont(PDType1Font.HELVETICA_BOLD, 14);
        content.beginText();
        content.newLineAtOffset(margin, yPosition);
        content.showText("TAGS");
        content.endText();
        yPosition -= leading * 1.5f;

        content.setFont(PDType1Font.HELVETICA, 11);
        content.beginText();
        content.newLineAtOffset(margin, yPosition);
        content.showText(String.join(", ", session.getMetrics().getEmotionTags()));
        content.endText();
      }
    }
  }

  public void generateStatisticsReport(User user, List<ActivitySession> sessions, Path outputPath)
      throws IOException {
    try (PDDocument document = new PDDocument()) {
      PDPage page = new PDPage(PDRectangle.A4);
      document.addPage(page);

      try (PDPageContentStream content = new PDPageContentStream(document, page)) {
        float margin = 50;
        float yPosition = page.getMediaBox().getHeight() - margin;
        float leading = 20;

        content.setFont(PDType1Font.HELVETICA_BOLD, 18);
        content.beginText();
        content.newLineAtOffset(margin, yPosition);
        content.showText("STATISTICS REPORT");
        content.endText();
        yPosition -= leading * 2;

        content.setFont(PDType1Font.HELVETICA, 12);
        content.beginText();
        content.newLineAtOffset(margin, yPosition);
        content.showText("User: " + user.getEffectiveDisplayName());
        content.endText();
        yPosition -= leading;

        content.beginText();
        content.newLineAtOffset(margin, yPosition);
        content.showText("Generated: " + DateTimeFormatter.ISO_LOCAL_DATE.format(LocalDate.now()));
        content.endText();
        yPosition -= leading * 2;

        double avgScore = sessions.stream()
            .mapToDouble(ActivitySession::overallScore)
            .average()
            .orElse(0);

        double maxScore = sessions.stream()
            .mapToDouble(ActivitySession::overallScore)
            .max()
            .orElse(0);

        double minScore = sessions.stream()
            .mapToDouble(ActivitySession::overallScore)
            .min()
            .orElse(0);

        long totalSeconds = sessions.stream()
            .filter(s -> s.getDuration() != null)
            .mapToLong(s -> s.getDuration().getSeconds())
            .sum();

        Duration totalTime = Duration.ofSeconds(totalSeconds);

        content.setFont(PDType1Font.HELVETICA_BOLD, 14);
        content.beginText();
        content.newLineAtOffset(margin, yPosition);
        content.showText("SUMMARY");
        content.endText();
        yPosition -= leading * 1.5f;

        content.setFont(PDType1Font.HELVETICA, 11);

        String[] summary = {
            "Total Sessions: " + sessions.size(),
            "Average Score: " + String.format("%.2f", avgScore),
            "Best Score: " + String.format("%.2f", maxScore),
            "Worst Score: " + String.format("%.2f", minScore),
            "Total Time: " + formatDuration(totalTime)
        };

        for (String line : summary) {
          content.beginText();
          content.newLineAtOffset(margin, yPosition);
          content.showText(line);
          content.endText();
          yPosition -= leading;
        }

        yPosition -= leading;

        content.setFont(PDType1Font.HELVETICA_BOLD, 14);
        content.beginText();
        content.newLineAtOffset(margin, yPosition);
        content.showText("RECENT SESSIONS");
        content.endText();
        yPosition -= leading * 1.5f;

        content.setFont(PDType1Font.HELVETICA, 10);

        int count = 0;
        for (ActivitySession session : sessions) {
          if (count >= 15) {
            break;
          }

          Activity activity = activities.findById(session.getActivityId()).orElse(null);
          String activityName = activity != null ? activity.getName() : "Unknown";
          String date = session.getStartedAt().toString().substring(0, 10);
          String score = String.format("%.2f", session.overallScore());

          content.beginText();
          content.newLineAtOffset(margin, yPosition);
          content.showText(date + " - " + activityName + " (Score: " + score + ")");
          content.endText();
          yPosition -= leading * 0.8f;
          count++;

          if (yPosition < margin + 50) {
            break;
          }
        }
      }

      document.save(outputPath.toFile());
    }
  }

  private static String formatDuration(Duration duration) {
    if (duration == null) {
      return "-";
    }
    long totalSeconds = duration.getSeconds();
    long hours = totalSeconds / 3600;
    long minutes = (totalSeconds % 3600) / 60;
    long seconds = totalSeconds % 60;

    if (hours > 0) {
      return String.format("%d:%02d:%02d", hours, minutes, seconds);
    }
    return String.format("%d:%02d", minutes, seconds);
  }
}
