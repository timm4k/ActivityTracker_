package com.activitytracker.repository;

import com.activitytracker.domain.activity.Activity;
import com.activitytracker.domain.activity.ActivityType;
import com.activitytracker.exception.RepositoryException;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.TimeZone;
import java.util.UUID;
import java.util.function.Predicate;

public final class PostgresActivityRepository implements Repository<Activity> {

  private final String jdbcUrl;
  private final String username;
  private final String password;

  static {
    System.setProperty("user.timezone", "UTC");
    TimeZone.setDefault(TimeZone.getTimeZone("UTC"));
    try {
      Class.forName("org.postgresql.Driver");
      System.out.println("[DEBUG] PostgreSQL driver loaded successfully");
    } catch (ClassNotFoundException ex) {
      System.err.println("[ERROR] PostgreSQL driver not found");
      System.err.println("[ERROR] Make sure postgresql-42.7.1.jar is in classpath");
    }
  }

  public PostgresActivityRepository(String host, int port, String dbName, String username,
      String password) {
    this.jdbcUrl = String.format("jdbc:postgresql://%s:%d/%s", host, port, dbName);
    this.username = username;
    this.password = password;
  }

  @Override
  public Activity create(Activity entity) {
    String sql = """
        INSERT INTO activities (id, user_id, name, type, description, custom_type_name, created_at, updated_at)
        VALUES (?, ?, ?, ?, ?, ?, ?, ?)
        """;

    try (Connection conn = getConnection();
        PreparedStatement stmt = conn.prepareStatement(sql)) {

      stmt.setObject(1, entity.getId());
      stmt.setObject(2, entity.getUserId());
      stmt.setString(3, entity.getName());
      stmt.setString(4, entity.getType().name());
      stmt.setString(5, entity.getDescription());
      stmt.setString(6, entity.getCustomTypeName());
      stmt.setTimestamp(7, Timestamp.from(entity.getCreatedAt()));
      stmt.setTimestamp(8, Timestamp.from(entity.getUpdatedAt()));

      stmt.executeUpdate();
      return entity;

    } catch (SQLException ex) {
      throw new RepositoryException("Failed to create activity", ex);
    }
  }

  @Override
  public Optional<Activity> findById(UUID id) {
    String sql = "SELECT * FROM activities WHERE id = ?";

    try (Connection conn = getConnection();
        PreparedStatement stmt = conn.prepareStatement(sql)) {

      stmt.setObject(1, id);
      ResultSet rs = stmt.executeQuery();

      if (rs.next()) {
        return Optional.of(mapRow(rs));
      }
      return Optional.empty();

    } catch (SQLException ex) {
      throw new RepositoryException("Failed to find activity by id", ex);
    }
  }

  @Override
  public List<Activity> findAll() {
    String sql = "SELECT * FROM activities ORDER BY created_at DESC";

    try (Connection conn = getConnection();
        PreparedStatement stmt = conn.prepareStatement(sql)) {

      ResultSet rs = stmt.executeQuery();
      List<Activity> result = new ArrayList<>();

      while (rs.next()) {
        result.add(mapRow(rs));
      }

      return result;

    } catch (SQLException ex) {
      throw new RepositoryException("Failed to find all activities", ex);
    }
  }

  @Override
  public List<Activity> findWhere(Predicate<Activity> filter) {
    return findAll().stream().filter(filter).toList();
  }

  @Override
  public Activity update(Activity entity) {
    String sql = """
        UPDATE activities
        SET name = ?, type = ?, description = ?, custom_type_name = ?, updated_at = ?
        WHERE id = ?
        """;

    try (Connection conn = getConnection();
        PreparedStatement stmt = conn.prepareStatement(sql)) {

      stmt.setString(1, entity.getName());
      stmt.setString(2, entity.getType().name());
      stmt.setString(3, entity.getDescription());
      stmt.setString(4, entity.getCustomTypeName());
      stmt.setTimestamp(5, Timestamp.from(entity.getUpdatedAt()));
      stmt.setObject(6, entity.getId());

      int rows = stmt.executeUpdate();
      if (rows == 0) {
        throw new RepositoryException("Activity not found: " + entity.getId());
      }

      return entity;

    } catch (SQLException ex) {
      throw new RepositoryException("Failed to update activity", ex);
    }
  }

  @Override
  public boolean deleteById(UUID id) {
    String sql = "DELETE FROM activities WHERE id = ?";

    try (Connection conn = getConnection();
        PreparedStatement stmt = conn.prepareStatement(sql)) {

      stmt.setObject(1, id);
      int rows = stmt.executeUpdate();
      return rows > 0;

    } catch (SQLException ex) {
      throw new RepositoryException("Failed to delete activity", ex);
    }
  }

  private Connection getConnection() throws SQLException {
    return DriverManager.getConnection(jdbcUrl, username, password);
  }

  private Activity mapRow(ResultSet rs) throws SQLException {
    UUID id = (UUID) rs.getObject("id");
    UUID userId = (UUID) rs.getObject("user_id");
    String name = rs.getString("name");
    ActivityType type = ActivityType.valueOf(rs.getString("type"));
    String description = rs.getString("description");
    String customTypeName = rs.getString("custom_type_name");

    Activity activity = new Activity(userId, name, type, description, customTypeName);

    try {
      var idField = activity.getClass().getSuperclass().getDeclaredField("id");
      idField.setAccessible(true);
      idField.set(activity, id);

      var createdAtField = activity.getClass().getSuperclass().getDeclaredField("createdAt");
      createdAtField.setAccessible(true);
      createdAtField.set(activity, rs.getTimestamp("created_at").toInstant());

      var updatedAtField = activity.getClass().getSuperclass().getDeclaredField("updatedAt");
      updatedAtField.setAccessible(true);
      updatedAtField.set(activity, rs.getTimestamp("updated_at").toInstant());

    } catch (Exception ex) {
      throw new RepositoryException("Failed to set entity fields", ex);
    }

    return activity;
  }
}
