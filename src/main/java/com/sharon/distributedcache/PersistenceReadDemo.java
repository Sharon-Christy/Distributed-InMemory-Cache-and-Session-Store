package com.sharon.distributedcache;

public class PersistenceReadDemo {

    public static void main(String[] args) {

        System.out.println("PERSISTENCE RECOVERY TEST");
        System.out.println("=========================");

        // Create a completely new cache manager
        UnifiedCacheManager manager =
                new UnifiedCacheManager(new ChainedSetIndex());

        // Retrieve the old record
        String value = manager.get("restart_test_user");

        System.out.println("\nRetrieved value: " + value);

        if ("Sharon".equals(value)) {

            System.out.println(
                    "SUCCESS: Data recovered from SQLite!"
            );

        } else {

            throw new IllegalStateException(
                    "Persistence recovery failed!"
            );
        }

        // Check that the recovered key is now indexed
        System.out.println(
                "Key exists in new index: " +
                manager.contains("restart_test_user")
        );

        // Delete the test record
        manager.remove("restart_test_user");

        System.out.println(
                "Record deleted after verification."
        );

        System.out.println("\nPERSISTENCE TEST PASSED");
    }
}