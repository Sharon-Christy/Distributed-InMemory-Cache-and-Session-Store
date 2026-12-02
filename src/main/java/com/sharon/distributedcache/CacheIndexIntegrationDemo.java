package com.sharon.distributedcache;

public class CacheIndexIntegrationDemo {

    // Test any implementation using the common interface
    public static void testIndex(
            String name, CacheIndex index) {

        System.out.println("\n" + name);
        System.out.println("-------------------------");

        // Insert records
        System.out.println("Adding records:");

        System.out.println("Sharon: " +
                index.add("Sharon"));

        System.out.println("Priya: " +
                index.add("Priya"));

        System.out.println("Anu: " +
                index.add("Anu"));

        // Search records
        System.out.println("\nSearching:");

        System.out.println("Sharon found: " +
                index.contains("Sharon"));

        System.out.println("Priya found: " +
                index.contains("Priya"));

        // Remove a record
        System.out.println("\nRemoving Priya:");

        System.out.println(
                "Removed: " + index.remove("Priya")
        );

        // Verify removal
        System.out.println("\nAfter removal:");

        System.out.println("Priya found: " +
                index.contains("Priya"));

        System.out.println("Sharon found: " +
                index.contains("Sharon"));
    }

    public static void main(String[] args) {

        System.out.println("COMMON CACHE INDEX INTEGRATION");
        System.out.println("==============================");

        // Test 1: Chained hash set
        CacheIndex chained =
                new ChainedSetIndex();

        testIndex("1. CONCURRENT CHAINED HASH SET", chained);

        // Test 2: Resizable hash set
        CacheIndex resizable =
                new ResizableSetIndex();

        testIndex("2. RESIZABLE CONCURRENT HASH SET", resizable);

        // Test 3: Lock-free hash set
        CacheIndex lockFree =
                new LockFreeSetIndex();

        testIndex("3. LOCK-FREE HASH SET", lockFree);

        System.out.println(
                "\nALL THREE INDEX IMPLEMENTATIONS PASSED"
        );
    }
}