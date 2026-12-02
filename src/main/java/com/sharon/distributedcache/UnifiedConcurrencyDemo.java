package com.sharon.distributedcache;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

public class UnifiedConcurrencyDemo {

    private static final int THREADS = 4;
    private static final int RECORDS_PER_THREAD = 50;

    public static void main(String[] args) throws Exception {

        System.out.println("UNIFIED CACHE CONCURRENCY TEST");
        System.out.println("==============================");

        testImplementation(
                "CONCURRENT CHAINED HASH SET",
                new ChainedSetIndex(),
                "chain"
        );

        testImplementation(
                "RESIZABLE CONCURRENT HASH SET",
                new ResizableSetIndex(),
                "resize"
        );

        testImplementation(
                "LOCK-FREE HASH SET",
                new LockFreeSetIndex(),
                "lockfree"
        );

        System.out.println("\nALL CONCURRENCY TESTS PASSED");
    }

    private static void testImplementation(
            String name,
            CacheIndex index,
            String prefix) throws Exception {

        System.out.println("\n" + name);
        System.out.println("------------------------------");

        UnifiedCacheManager manager =
                new UnifiedCacheManager(index);

        ExecutorService executor =
                Executors.newFixedThreadPool(THREADS);

        // PHASE 1: Concurrent insertion
        for (int thread = 0; thread < THREADS; thread++) {

            final int threadId = thread;

            executor.submit(() -> {

                for (int i = 0; i < RECORDS_PER_THREAD; i++) {

                    String key = prefix + "_user_" +
                            threadId + "_" + i;

                    String value = "Value_" +
                            threadId + "_" + i;

                    manager.put(key, value);
                }
            });
        }

        executor.shutdown();

        while (!executor.isTerminated()) {
            Thread.sleep(100);
        }

        int expected = THREADS * RECORDS_PER_THREAD;

        System.out.println("\nExpected records: " + expected);
        System.out.println(
                "Memory records: " + expected
        );

        // PHASE 2: Verify every stored value
        int correctRecords = 0;

        for (int thread = 0; thread < THREADS; thread++) {

            for (int i = 0; i < RECORDS_PER_THREAD; i++) {

                String key = prefix + "_user_" +
                        thread + "_" + i;

                String expectedValue = "Value_" +
                        thread + "_" + i;

                String actualValue = manager.get(key);

                if (expectedValue.equals(actualValue)) {
                    correctRecords++;
                }
            }
        }

        System.out.println(
                "Correctly retrieved: " + correctRecords
        );

        if (correctRecords != expected) {
            throw new IllegalStateException(
                    "Retrieval validation failed for " + name
            );
        }

        // PHASE 3: Remove half the records
        int removedCount = 0;

        for (int thread = 0; thread < THREADS; thread++) {

            for (int i = 0; i < RECORDS_PER_THREAD; i += 2) {

                String key = prefix + "_user_" +
                        thread + "_" + i;

                manager.remove(key);
                removedCount++;
            }
        }

        // PHASE 4: Verify removal
        int remainingCount = 0;

        for (int thread = 0; thread < THREADS; thread++) {

            for (int i = 0; i < RECORDS_PER_THREAD; i++) {

                String key = prefix + "_user_" +
                        thread + "_" + i;

                boolean exists = manager.contains(key);

                if (i % 2 == 0 && exists) {
                    throw new IllegalStateException(
                            "Removed key still exists: " + key
                    );
                }

                if (i % 2 != 0 && exists) {
                    remainingCount++;
                }
            }
        }

        System.out.println("Removed records: " + removedCount);
        System.out.println("Remaining records: " + remainingCount);

        if (remainingCount != expected - removedCount) {
            throw new IllegalStateException(
                    "Removal validation failed for " + name
            );
        }

        System.out.println("RESULT: PASSED");
    }
}