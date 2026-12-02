package com.sharon.distributedcache;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class CachePersistence {

    // Save or update a record in SQLite
    public synchronized void save(String key, String value) {

        String sql = """
                INSERT OR REPLACE INTO cache_entries
                (cache_key, cache_value)
                VALUES (?, ?)
                """;

        try (Connection connection = CacheDatabase.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, key);
            statement.setString(2, value);

            statement.executeUpdate();

        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Failed to save key: " + key, e
            );
        }
    }

    // Retrieve a record from SQLite
    public String get(String key) {

        String sql = """
                SELECT cache_value
                FROM cache_entries
                WHERE cache_key = ?
                """;

        try (Connection connection = CacheDatabase.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, key);

            try (ResultSet result = statement.executeQuery()) {
                if (result.next()) {
                    return result.getString("cache_value");
                }
            }

        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Failed to retrieve key: " + key, e
            );
        }

        return null;
    }

    // Delete a record from SQLite
    public synchronized void delete(String key) {

        String sql = """
                DELETE FROM cache_entries
                WHERE cache_key = ?
                """;

        try (Connection connection = CacheDatabase.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, key);

            statement.executeUpdate();

        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Failed to delete key: " + key, e
            );
        }
    }
}