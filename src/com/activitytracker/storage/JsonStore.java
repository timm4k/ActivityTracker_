package com.activitytracker.storage;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.lang.reflect.Type;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.time.Instant;

public final class JsonStore {

  private static final Gson GSON = new GsonBuilder()
      .setPrettyPrinting()
      .registerTypeAdapter(Instant.class, new InstantAdapter())
      .registerTypeAdapter(Duration.class, new DurationAdapter())
      .create();

  private JsonStore() {
  }

  public static void write(Path path, Object data) throws IOException {
    Files.createDirectories(path.getParent());
    try (BufferedWriter writer = Files.newBufferedWriter(path, StandardCharsets.UTF_8)) {
      GSON.toJson(data, writer);
    }
  }

  public static <T> T read(Path path, Class<T> type) throws IOException {
    try (BufferedReader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
      return GSON.fromJson(reader, type);
    }
  }

  public static <T> T readList(Path path, Type typeOfT) throws IOException {
    try (BufferedReader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
      return GSON.fromJson(reader, typeOfT);
    }
  }
}