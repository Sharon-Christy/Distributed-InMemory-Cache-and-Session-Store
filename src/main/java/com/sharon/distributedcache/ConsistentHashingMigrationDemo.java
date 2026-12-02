
package com.sharon.distributedcache;

import java.util.*;

public class ConsistentHashingMigrationDemo {

    public static void main(String[] args) {

        System.out.println("CONSISTENT HASHING DATA MIGRATION");
        System.out.println("---------------------------------");

        ConsistentHashingManager manager =
                new ConsistentHashingManager();

        // Step 1: Add three nodes
        System.out.println("\n1. ADD THREE NODES");

        manager.addNode("Node-1");
        manager.addNode("Node-2");
        manager.addNode("Node-3");

        // Step 2: Store 20 user records
        System.out.println("\n2. STORE USER DATA");

        for (int i = 1; i <= 20; i++) {

            String key = "user" + i;
            String value = "User" + i;

            manager.put(key, value);
        }

        // Step 3: Display data before migration
        System.out.println("\n3. BEFORE MIGRATION");

        manager.displayNodes();

        // Step 4: Add Node-4 and migrate data
        System.out.println("\n4. ADD NODE-4 AND MIGRATE");

        int moved = manager.addNodeWithMigration("Node-4");

        System.out.println("Keys migrated: " + moved);

        // Step 5: Display data after migration
        System.out.println("\n5. AFTER MIGRATION");

        manager.displayNodes();

        // Step 6: Verify all user records
        System.out.println("\n6. VERIFY DATA");

        int successful = 0;

        for (int i = 1; i <= 20; i++) {

            String key = "user" + i;

            String expected = "User" + i;

            String actual = manager.get(key);

            if (expected.equals(actual)) {
                successful++;
                System.out.println(
                        key + " -> " + actual + " | SUCCESS"
                );
            } else {
                System.out.println(
                        key + " -> DATA MISSING"
                );
            }
        }

        // Step 7: Final result
        System.out.println("\n7. FINAL RESULT");

        System.out.println("Total records: 20");

        System.out.println("Successfully verified: " + successful);

        System.out.println(
                "Data migration: " +
                (successful == 20 ? "SUCCESS" : "FAILED")
        );
    }
}
