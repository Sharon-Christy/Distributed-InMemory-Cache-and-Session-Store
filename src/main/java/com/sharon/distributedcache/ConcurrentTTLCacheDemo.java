
package com.sharon.distributedcache;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

public class ConcurrentTTLCacheDemo {

    public static void main(String[] args)
            throws InterruptedException {

        System.out.println("CONCURRENT LRU + TTL CACHE DEMO");
        System.out.println("--------------------------------");

        // Step 1: Create cache with capacity 5 and TTL 3 seconds
        ConcurrentTTLCache<String, String> cache =
                new ConcurrentTTLCache<>(5, 3000);

        // Step 2: Insert five users
        System.out.println("\n1. INSERT FIVE USERS");

        cache.put("user101", "Sharon");
        cache.put("user102", "Priya");
        cache.put("user103", "Anu");
        cache.put("user104", "Rahul");
        cache.put("user105", "John");

        cache.displayCache();

        // Step 3: Access user101
        System.out.println("\n2. ACCESS user101");

        System.out.println(
                "Retrieved: " + cache.get("user101")
        );

        // Step 4: Insert another user
        System.out.println("\n3. INSERT user106");

        cache.put("user106", "David");

        System.out.println("\nCache after LRU eviction:");

        cache.displayCache();

        // Step 5: Test the removed record
        System.out.println("\n4. CHECK EVICTED RECORD");

        System.out.println(
                "user102: " + cache.get("user102")
        );

        // Step 6: Run concurrent operations
        System.out.println("\n5. RUN FOUR THREADS");

        ExecutorService executor =
                Executors.newFixedThreadPool(4);

        for (int t = 1; t <= 4; t++) {

            final int threadId = t;

            executor.submit(() -> {

                for (int i = 1; i <= 2; i++) {

                    String key =
                            "T" + threadId + "_user" + i;

                    cache.put(key, "Value" + i);

                    cache.get(key);
                }

                System.out.println(
                        "Thread " + threadId + " completed."
                );
            });
        }

        executor.shutdown();

        boolean completed = executor.awaitTermination(
                1, TimeUnit.MINUTES
        );

        System.out.println(
                "Thread execution: " +
                (completed ? "COMPLETED" : "TIMEOUT")
        );

        System.out.println(
                "Cache size: " + cache.size()
        );

        // Step 7: Wait for TTL expiration
        System.out.println("\n6. WAIT FOR TTL EXPIRATION");

        System.out.println("Waiting for 4 seconds...");

        Thread.sleep(4000);

        // Step 8: Remove expired records
        cache.cleanupExpired();

        System.out.println("\n7. AFTER TTL CLEANUP");

        System.out.println(
                "Remaining records: " + cache.size()
        );

        System.out.println(
                "TTL test: " +
                (cache.size() == 0 ? "PASSED" : "FAILED")
        );

        System.out.println("\nCONCURRENT LRU + TTL DEMO COMPLETED");
    }
}
