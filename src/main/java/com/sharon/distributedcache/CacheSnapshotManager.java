
package com.sharon.distributedcache;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class CacheSnapshotManager {

    // Create snapshot tables
    public void createSnapshotTables() {

        String snapshotSQL = """
                CREATE TABLE IF NOT EXISTS cache_snapshots (
                    snapshot_id INTEGER PRIMARY KEY AUTOINCREMENT,
                    snapshot_time DATETIME DEFAULT CURRENT_TIMESTAMP
                )
                """;

        String entriesSQL = """
                CREATE TABLE IF NOT EXISTS cache_snapshot_entries (
                    snapshot_id INTEGER,
                    cache_key TEXT,
                    cache_value TEXT,
                    PRIMARY KEY (snapshot_id, cache_key)
                )
                """;

        try (Connection connection = CacheDatabase.getConnection();
             Statement statement = connection.createStatement()) {

            statement.execute(snapshotSQL);
            statement.execute(entriesSQL);

            System.out.println("Snapshot tables ready!");

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // Create a snapshot of current cache records
    public void createSnapshot() {

        String insertSnapshot = """
                INSERT INTO cache_snapshots DEFAULT VALUES
                """;

        String copyData = """
                INSERT INTO cache_snapshot_entries
                (snapshot_id, cache_key, cache_value)
                SELECT ?, cache_key, cache_value
                FROM cache_entries
                """;

        try (Connection connection = CacheDatabase.getConnection()) {

            connection.setAutoCommit(false);

            try {
                long snapshotId;

                try (Statement statement = connection.createStatement()) {
                    statement.executeUpdate(insertSnapshot);

                    try (ResultSet result =
                                 statement.executeQuery("SELECT last_insert_rowid()")) {
                        result.next();
                        snapshotId = result.getLong(1);
                    }
                }

                try (PreparedStatement statement =
                             connection.prepareStatement(copyData)) {

                    statement.setLong(1, snapshotId);
                    int records = statement.executeUpdate();

                    connection.commit();

                    System.out.println("Snapshot created successfully!");
                    System.out.println("Snapshot ID: " + snapshotId);
                    System.out.println("Records saved: " + records);
                }

            } catch (SQLException e) {
                connection.rollback();
                throw e;
            }

        } catch (SQLException e) {
            System.out.println("Snapshot creation failed!");
            e.printStackTrace();
        }
    }

    // Restore the latest snapshot
    public void restoreLatestSnapshot() {

        String findSnapshot = """
                SELECT MAX(snapshot_id)
                FROM cache_snapshots
                """;

        String deleteCurrentData =
                "DELETE FROM cache_entries";

        String restoreData = """
                INSERT INTO cache_entries (cache_key, cache_value)
                SELECT cache_key, cache_value
                FROM cache_snapshot_entries
                WHERE snapshot_id = ?
                """;

        try (Connection connection = CacheDatabase.getConnection()) {

            connection.setAutoCommit(false);

            try {
                long snapshotId;

                try (Statement statement = connection.createStatement();
                     ResultSet result = statement.executeQuery(findSnapshot)) {

                    result.next();
                    snapshotId = result.getLong(1);

                    if (result.wasNull()) {
                        System.out.println("No snapshot available!");
                        connection.rollback();
                        return;
                    }
                }

                try (Statement statement = connection.createStatement()) {
                    statement.executeUpdate(deleteCurrentData);
                }

                try (PreparedStatement statement =
                             connection.prepareStatement(restoreData)) {

                    statement.setLong(1, snapshotId);
                    int records = statement.executeUpdate();

                    connection.commit();

                    System.out.println("Snapshot recovered successfully!");
                    System.out.println("Restored Snapshot ID: " + snapshotId);
                    System.out.println("Records restored: " + records);
                }

            } catch (SQLException e) {
                connection.rollback();
                throw e;
            }

        } catch (SQLException e) {
            System.out.println("Recovery failed!");
            e.printStackTrace();
        }
    }
}
