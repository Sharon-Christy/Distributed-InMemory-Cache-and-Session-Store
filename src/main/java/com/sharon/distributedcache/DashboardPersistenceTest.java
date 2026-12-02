
package com.sharon.distributedcache;

import java.util.UUID;

public class DashboardPersistenceTest {

    public static void main(String[] args) {

        System.out.println("DATABASE PERSISTENCE TEST");
        System.out.println("=========================");

        String key = "dashboard_test_" + UUID.randomUUID();
        String expectedValue = "Persistence_Verified";

        try {
            CacheDatabase.createTable();

            CachePersistence first = new CachePersistence();

            // Save the record into SQLite
            first.save(key, expectedValue);

            System.out.println("Step 1: Record saved to SQLite.");

            // Read using a fresh persistence object
            CachePersistence second = new CachePersistence();

            String actualValue = second.get(key);

            if (!expectedValue.equals(actualValue)) {
                throw new IllegalStateException(
                    "Retrieved value does not match."
                );
            }

            System.out.println("Step 2: Record retrieved successfully.");
            System.out.println("Expected: " + expectedValue);
            System.out.println("Retrieved: " + actualValue);

            // Remove the temporary test record
            second.delete(key);

            System.out.println("Step 3: Temporary record cleaned up.");
            System.out.println("PERSISTENCE TEST PASSED");

        } catch (Exception e) {

            System.err.println("PERSISTENCE TEST FAILED");
            e.printStackTrace();

            System.exit(1);
        }
    }
}
