package com.sharon.distributedcache;

public class FinalIntegrationValidationDemo {

    public static void main(String[] args) {

        System.out.println("FINAL INTEGRATION VALIDATION");
        System.out.println("============================");

        testImplementation(
                "CHAINED HASH SET",
                new ChainedSetIndex(),
                "final_chain"
        );

        testImplementation(
                "RESIZABLE HASH SET",
                new ResizableSetIndex(),
                "final_resize"
        );

        testImplementation(
                "LOCK-FREE HASH SET",
                new LockFreeSetIndex(),
                "final_lockfree"
        );

        System.out.println("\nALL FINAL INTEGRATION TESTS PASSED");
    }

    private static void testImplementation(
            String name,
            CacheIndex index,
            String prefix) {

        System.out.println("\n" + name);
        System.out.println("----------------------------");

        UnifiedCacheManager manager =
                new UnifiedCacheManager(index);

        String key1 = prefix + "_user101";
        String key2 = prefix + "_user102";

        // 1. Store records
        manager.put(key1, "Sharon");
        manager.put(key2, "Priya");

        // 2. Retrieve and verify
        String value = manager.get(key1);

        if (!"Sharon".equals(value)) {
            throw new IllegalStateException(
                    "Retrieval failed!"
            );
        }

        System.out.println("Retrieval: PASSED");

        // 3. Check existence
        if (!manager.contains(key2)) {
            throw new IllegalStateException(
                    "Contains check failed!"
            );
        }

        System.out.println("Contains: PASSED");

        // 4. Remove a record
        manager.remove(key2);

        // 5. Verify removal
        if (manager.contains(key2)) {
            throw new IllegalStateException(
                    "Removal failed!"
            );
        }

        System.out.println("Removal: PASSED");

        // 6. Verify remaining record
        if (!manager.contains(key1)) {
            throw new IllegalStateException(
                    "Remaining record missing!"
            );
        }

        System.out.println("Remaining record: PASSED");

        manager.displayStatus();

        // Clean up test data
        manager.remove(key1);

        System.out.println("RESULT: PASSED");
    }
}