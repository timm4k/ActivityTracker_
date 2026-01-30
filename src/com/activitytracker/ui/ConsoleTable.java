package com.activitytracker.ui;

import java.util.ArrayList;
import java.util.List;

public final class ConsoleTable {

  private final List<String> headers;
  private final List<List<String>> rows;

  public ConsoleTable(List<String> headers) {
    this.headers = List.copyOf(headers);
    this.rows = new ArrayList<>();
  }

  public void addRow(List<String> row) {
    rows.add(row);
  }

  public String render() {
    int cols = headers.size();
    int[] widths = new int[cols];

    for (int i = 0; i < cols; i++) {
      widths[i] = headers.get(i).length();
    }

    for (List<String> row : rows) {
      for (int i = 0; i < cols; i++) {
        String cell = safe(row, i);
        widths[i] = Math.max(widths[i], cell.length());
      }
    }

    StringBuilder sb = new StringBuilder();
    sb.append(line(widths));
    sb.append(rowColored(headers, widths));
    sb.append(line(widths));

    for (List<String> row : rows) {
      sb.append(row(row, widths));
    }

    sb.append(line(widths));
    return sb.toString();
  }

  private static String line(int[] widths) {
    StringBuilder sb = new StringBuilder();
    sb.append("+");
    for (int w : widths) {
      sb.append("-".repeat(w + 2)).append("+");
    }
    sb.append("\n");
    return sb.toString();
  }

  private static String row(List<String> cells, int[] widths) {
    StringBuilder sb = new StringBuilder();
    sb.append("|");
    for (int i = 0; i < widths.length; i++) {
      String cell = safe(cells, i);
      sb.append(" ").append(padRight(cell, widths[i])).append(" |");
    }
    sb.append("\n");
    return sb.toString();
  }

  private static String rowColored(List<String> cells, int[] widths) {
    StringBuilder sb = new StringBuilder();
    sb.append("|");
    for (int i = 0; i < widths.length; i++) {
      String cell = safe(cells, i);
      sb.append(" ").append(Ansi.blue(padRight(cell, widths[i]))).append(" |");
    }
    sb.append("\n");
    return sb.toString();
  }

  private static String safe(List<String> row, int idx) {
    if (idx >= row.size()) {
      return "";
    }
    String v = row.get(idx);
    return v == null ? "" : v;
  }

  private static String padRight(String s, int width) {
    if (s.length() >= width) {
      return s;
    }
    return s + " ".repeat(width - s.length());
  }
}
