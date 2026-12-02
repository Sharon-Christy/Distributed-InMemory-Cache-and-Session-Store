
package com.sharon.distributedcache;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;

public class ThreadSafeLRUDemo {

    public static void main(String[] args)
            throws InterruptedException {

        System.out.println("THREAD-SAFE LRU CACHE DEMO");
        System.out.println("--------------------------");

        // Step 1: Create cache
        ThreadSafeLRUCache<String, String> cache =
                new ThreadSafeLRUCache<>(1000);

        // Step 2: Create four threads
        ExecutorService executor =
                Executors.newFixedThreadPool(4);

        System.out.println("\n1. START FOUR THREADS");

        // Step 3: Each thread inserts 100 records
        for (int t = 1; t <= 4; t++) {

            final int threadId = t;

            executor.submit(() -> {

                for (int i = 1; i <= 100; i++) {

                    String key =
                            "T" + threadId + "_user" + i;

                    String value =
                            "User" + i;

                    cache.put(key, value);

                    cache.get(key);
                }

                System.out.println(
                        "Thread " + threadId +
                        " completed."
                );
            });
        }

        // Step 4: Stop accepting new tasks
        executor.shutdown();

        // Step 5: Wait for all threads
        executor.awaitTermination(
                1, TimeUnit.MINUTES
        );

        // Step 6: Display final result
        System.out.println("\n2. FINAL RESULT");

        System.out.println(
                "Total records: " + cache.size()
        );

        System.out.println(
                "Expected records: 400"
        );

        System.out.println(
                "Thread-safe test: " +
                (cache.size() == 400 ? "PASSED" : "FAILED")
        );

        // Step 7: Display a few records
        System.out.println("\n3. CACHE CONTENTS");

        cache.displayCache();

        System.out.println("\nTHREAD-SAFE LRU COMPLETED");
    }
}
