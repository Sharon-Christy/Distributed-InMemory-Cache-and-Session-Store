package com.sharon.distributedcache;

public class UnifiedCacheManagerDemo {

    public static void main(String[] args) {

        System.out.println("UNIFIED CACHE MANAGER TEST");
        System.out.println("==========================");

        // Test 1: Chained Hash Set
        System.out.println("\n1. CHAINED HASH SET");

        testCache(
                new UnifiedCacheManager(new ChainedSetIndex()),
                "chained"
        );

        // Test 2: Resizable Hash Set
        System.out.println("\n2. RESIZABLE HASH SET");

        testCache(
                new UnifiedCacheManager(new ResizableSetIndex()),
                "resizable"
        );

        // Test 3: Lock-Free Hash Set
        System.out.println("\n3. LOCK-FREE HASH SET");

        testCache(
                new UnifiedCacheManager(new LockFreeSetIndex()),
                "lockfree"
        );

        System.out.println("\nALL UNIFIED CACHE TESTS COMPLETED");
    }

    private static void testCache(
            UnifiedCacheManager manager,
            String prefix) {

        String key1 = prefix + "_user101";
        String key2 = prefix + "_user102";

        // Store records
        manager.put(key1, "Sharon");
        manager.put(key2, "Priya");

        // Retrieve a record
        String value = manager.get(key1);

        System.out.println("Retrieved value: " + value);

        // Check key
        System.out.println(
                "Key exists: " + manager.contains(key2)
        );

        // Remove record
        manager.remove(key2);

        // Verify removal
        System.out.println(
                "After removal: " + manager.contains(key2)
        );

        manager.displayStatus();
    }
}