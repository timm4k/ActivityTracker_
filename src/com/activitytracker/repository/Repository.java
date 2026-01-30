package com.activitytracker.repository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.function.Predicate;

public interface Repository<T> {

  T create(T entity);

  Optional<T> findById(UUID id);

  List<T> findAll();

  List<T> findWhere(Predicate<T> filter);

  T update(T entity);

  boolean deleteById(UUID id);
}
