package com.activitytracker.service;

import com.activitytracker.domain.activity.Activity;
import com.activitytracker.repository.PostgresActivityRepository;
import com.activitytracker.repository.Repository;
import java.util.List;
import java.util.Objects;

public final class DatabaseSyncService {

  private final Repository<Activity> jsonRepo;
  private final PostgresActivityRepository postgresRepo;

  public DatabaseSyncService(
      Repository<Activity> jsonRepo,
      String host,
      int port,
      String dbName,
      String user,
      String password
  ) {
    this.jsonRepo = Objects.requireNonNull(jsonRepo);
    this.postgresRepo = new PostgresActivityRepository(host, port, dbName, user, password);
  }

  public int syncActivitiesToPostgres() {
    List<Activity> activities = jsonRepo.findAll();

    for (Activity activity : activities) {
      try {
        if (postgresRepo.findById(activity.getId()).isEmpty()) {
          postgresRepo.create(activity);
        } else {
          postgresRepo.update(activity);
        }
      } catch (Exception ex) {
        System.err.println("Failed to sync activity: " + activity.getId() + " " + ex.getMessage());
      }
    }

    return activities.size();
  }

  public void clearPostgresActivities() {
    List<Activity> all = postgresRepo.findAll();
    for (Activity activity : all) {
      postgresRepo.deleteById(activity.getId());
    }
  }

  public boolean isPostgresAvailable() {
    try {
      postgresRepo.findAll();
      return true;
    } catch (Exception ex) {
      return false;
    }
  }
}
