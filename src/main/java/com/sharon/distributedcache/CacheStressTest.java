
package com.sharon.distributedcache;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.ArrayList;
import java.util.List;

public class CacheStressTest {

    public static void main(String[] args) throws Exception {

        // Shared concurrent cache
        ConcurrentHashMap<String, String> cache =
                new ConcurrentHashMap<>();

        int numberOfThreads = 10;
        int recordsPerThread = 1000;

        ExecutorService executor =
                Executors.newFixedThreadPool(numberOfThreads);

        List<Future<?>> tasks = new ArrayList<>();

        System.out.println("CONCURRENT CACHE STRESS TEST");
        System.out.println("----------------------------");

        // PHASE 1: INSERTION
        System.out.println("\n1. CONCURRENT INSERTION");

        for (int i = 0; i < numberOfThreads; i++) {

            final int threadId = i;

            Future<?> task = executor.submit(() -> {

                for (int j = 0; j < recordsPerThread; j++) {

                    String key =
                            "Thread" + threadId + "_User" + j;

                    cache.put(key, "Value" + j);
                }
            });

            tasks.add(task);
        }

        // Wait for all insertion tasks
        for (Future<?> task : tasks) {
            task.get();
        }

        tasks.clear();

        System.out.println("Insertion completed!");
        System.out.println("Total records: " + cache.size());

        // PHASE 2: RETRIEVAL
        System.out.println("\n2. CONCURRENT RETRIEVAL");

        for (int i = 0; i < numberOfThreads; i++) {

            final int threadId = i;

            Future<?> task = executor.submit(() -> {

                for (int j = 0; j < recordsPerThread; j++) {

                    String key =
                            "Thread" + threadId + "_User" + j;

                    cache.get(key);
                }
            });

            tasks.add(task);
        }

        for (Future<?> task : tasks) {
            task.get();
        }

        tasks.clear();

        System.out.println("Retrieval completed!");

        // PHASE 3: DELETION
        System.out.println("\n3. CONCURRENT DELETION");

        for (int i = 0; i < numberOfThreads; i++) {

            final int threadId = i;

            Future<?> task = executor.submit(() -> {

                for (int j = 0; j < recordsPerThread; j++) {

                    String key =
                            "Thread" + threadId + "_User" + j;

                    cache.remove(key);
                }
            });

            tasks.add(task);
        }

        for (Future<?> task : tasks) {
            task.get();
        }

        System.out.println("Deletion completed!");

        // FINAL RESULT
        System.out.println("\n4. FINAL RESULT");

        System.out.println("Remaining records: " + cache.size());

        executor.shutdown();

        System.out.println("\nSTRESS TEST COMPLETED!");
    }
}
