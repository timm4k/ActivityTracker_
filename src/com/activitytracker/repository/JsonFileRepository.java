package com.activitytracker.repository;

import com.activitytracker.domain.BaseEntity;
import com.activitytracker.storage.JsonStore;
import java.io.IOException;
import java.lang.reflect.Type;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Function;
import java.util.function.Predicate;

public final class JsonFileRepository<T extends BaseEntity> implements Repository<T> {

  private final Path file;
  private final Type listType;
  private final Function<T, UUID> idExtractor;
  private final boolean autoPersist;

  private final Map<UUID, T> cache;
  private boolean dirty;

  public JsonFileRepository(Path file, Type listType, Function<T, UUID> idExtractor,
      boolean autoPersist) {
    this.file = Objects.requireNonNull(file);
    this.listType = Objects.requireNonNull(listType);
    this.idExtractor = Objects.requireNonNull(idExtractor);
    this.autoPersist = autoPersist;

    this.cache = new HashMap<>();
    this.dirty = false;

    loadOrEmpty();
  }

  @Override
  public T create(T entity) {
    Objects.requireNonNull(entity);
    UUID id = idExtractor.apply(entity);
    if (cache.containsKey(id)) {
      throw new IllegalArgumentException("Entity already exists: " + id);
    }
    cache.put(id, entity);
    markDirty();
    return entity;
  }

  @Override
  public Optional<T> findById(UUID id) {
    return Optional.ofNullable(cache.get(id));
  }

  @Override
  public List<T> findAll() {
    return new ArrayList<>(cache.values());
  }

  @Override
  public List<T> findWhere(Predicate<T> filter) {
    return cache.values().stream().filter(filter).toList();
  }

  @Override
  public T update(T entity) {
    Objects.requireNonNull(entity);
    UUID id = idExtractor.apply(entity);
    if (!cache.containsKey(id)) {
      throw new IllegalArgumentException("Entity not found: " + id);
    }
    cache.put(id, entity);
    markDirty();
    return entity;
  }

  @Override
  public boolean deleteById(UUID id) {
    boolean removed = cache.remove(id) != null;
    if (removed) {
      markDirty();
    }
    return removed;
  }

  public void deleteWhere(Predicate<T> filter) {
    List<UUID> toRemove = cache.values().stream()
        .filter(filter)
        .map(idExtractor)
        .toList();

    for (UUID id : toRemove) {
      cache.remove(id);
    }

    if (!toRemove.isEmpty()) {
      markDirty();
    }
  }

  public void flush() {
    if (!dirty) {
      return;
    }
    try {
      List<T> list = new ArrayList<>(cache.values());
      JsonStore.write(file, list);
      dirty = false;
    } catch (IOException ex) {
      throw new RuntimeException("Failed to flush repository to file: " + file, ex);
    }
  }

  private void markDirty() {
    dirty = true;
    if (autoPersist) {
      flush();
    }
  }

  private void loadOrEmpty() {
    if (!Files.exists(file)) {
      return;
    }
    try {
      List<T> list = JsonStore.readList(file, listType);
      if (list != null) {
        for (T entity : list) {
          UUID id = idExtractor.apply(entity);
          cache.put(id, entity);
        }
      }
    } catch (IOException ex) {
      throw new RuntimeException("Failed to load repository from file: " + file, ex);
    }
  }
}
