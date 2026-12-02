package com.sharon.distributedcache;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

public class IntegratedConcurrencyDemo {

    public static void main(String[] args) throws Exception {

        IntegratedCacheSystem cache =
                new IntegratedCacheSystem();

        int threadCount = 4;
        int recordsPerThread = 100;

        ExecutorService executor =
                Executors.newFixedThreadPool(threadCount);

        Future<?>[] tasks = new Future<?>[threadCount];

        System.out.println("INTEGRATED CONCURRENCY TEST");
        System.out.println("===========================");

        long startTime = System.currentTimeMillis();

        // Start multiple threads
        for (int t = 0; t < threadCount; t++) {

            final int threadId = t;

            tasks[t] = executor.submit(() -> {

                for (int i = 1; i <= recordsPerThread; i++) {

                    String key =
                            "thread-" + threadId + "-user-" + i;

                    String value =
                            "User-" + threadId + "-" + i;

                    cache.put(key, value);
                }
            });
        }

        // Wait for all threads to finish
        for (Future<?> task : tasks) {
            task.get();
        }

        executor.shutdown();

        long endTime = System.currentTimeMillis();

        int expectedRecords =
                threadCount * recordsPerThread;

        System.out.println("\nTEST RESULTS");

        System.out.println("Number of threads: " + threadCount);
        System.out.println("Records per thread: " + recordsPerThread);
        System.out.println("Expected operations: " + expectedRecords);

        System.out.println(
                "Execution time: " +
                (endTime - startTime) + " ms"
        );

        // Display actual memory cache size
        cache.displayCacheStatus();

        System.out.println("\nCONCURRENCY TEST COMPLETED");
    }
}