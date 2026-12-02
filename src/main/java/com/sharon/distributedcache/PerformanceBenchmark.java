
package com.sharon.distributedcache;

import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;

public class PerformanceBenchmark {

    private static final int THREADS = 4;
    private static final int KEYS_PER_THREAD = 5000;
    private static final int TOTAL_KEYS = THREADS * KEYS_PER_THREAD;
    private static final int WARMUP_RUNS = 2;
    private static final int MEASURED_RUNS = 5;

    interface SetAdapter {
        boolean add(String key);
        boolean contains(String key);
    }

    private static String key(int number) {
        return "User" + number;
    }

    private static class Result {
        double averageMs;
        double averageThroughput;
        int verified;

        Result(double ms, double throughput, int verified) {
            this.averageMs = ms;
            this.averageThroughput = throughput;
            this.verified = verified;
        }
    }

    private static Result benchmarkConcurrent(
            String name,
            java.util.function.Supplier<SetAdapter> factory)
            throws Exception {

        double totalMs = 0;
        double totalThroughput = 0;
        int finalVerified = 0;

        for (int run = 0; run < WARMUP_RUNS + MEASURED_RUNS; run++) {

            SetAdapter set = factory.get();

            ExecutorService executor =
                    Executors.newFixedThreadPool(THREADS);

            CountDownLatch ready = new CountDownLatch(THREADS);
            CountDownLatch startSignal = new CountDownLatch(1);

            AtomicInteger successfulAdds = new AtomicInteger();

            Future<?>[] tasks = new Future<?>[THREADS];

            for (int t = 0; t < THREADS; t++) {
                final int threadNumber = t;

                tasks[t] = executor.submit(() -> {
                    ready.countDown();

                    try {
                        startSignal.await();
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                        return;
                    }

                    for (int i = 1; i <= KEYS_PER_THREAD; i++) {
                        String currentKey =
                                key(threadNumber * KEYS_PER_THREAD + i);

                        if (set.add(currentKey)) {
                            successfulAdds.incrementAndGet();
                        }
                    }
                });
            }

            ready.await();

            long start = System.nanoTime();
            startSignal.countDown();

            for (Future<?> task : tasks) {
                task.get();
            }

            long end = System.nanoTime();

            executor.shutdown();

            int verified = 0;

            for (int i = 1; i <= TOTAL_KEYS; i++) {
                if (set.contains(key(i))) {
                    verified++;
                }
            }

            if (successfulAdds.get() != TOTAL_KEYS
                    || verified != TOTAL_KEYS) {
                throw new IllegalStateException(
                        name + " failed verification in run " + (run + 1)
                );
            }

            double seconds = (end - start) / 1_000_000_000.0;
            double milliseconds = seconds * 1000.0;
            double throughput = TOTAL_KEYS / seconds;

            if (run >= WARMUP_RUNS) {
                totalMs += milliseconds;
                totalThroughput += throughput;
            }

            finalVerified = verified;
        }

        return new Result(
                totalMs / MEASURED_RUNS,
                totalThroughput / MEASURED_RUNS,
                finalVerified
        );
    }

    private static void printResult(String name, Result result) {
        System.out.println("\n" + name);
        System.out.println("Verified elements: " + result.verified);
        System.out.printf("Average execution time: %.3f ms%n",
                result.averageMs);
        System.out.printf("Average throughput: %.0f operations/sec%n",
                result.averageThroughput);
    }

    public static void main(String[] args) throws Exception {

        System.out.println("==================================");
        System.out.println(" FAIRER CONCURRENT HASH SET BENCHMARK");
        System.out.println("==================================");

        System.out.println("Worker threads: " + THREADS);
        System.out.println("Keys per run: " + TOTAL_KEYS);
        System.out.println("Warm-up runs: " + WARMUP_RUNS);
        System.out.println("Measured runs: " + MEASURED_RUNS);

        Result concurrentMap = benchmarkConcurrent(
                "1. JAVA CONCURRENTHASHMAP",
                () -> new SetAdapter() {
                    private final ConcurrentHashMap<String, Boolean> map =
                            new ConcurrentHashMap<>();

                    public boolean add(String key) {
                        return map.putIfAbsent(key, true) == null;
                    }

                    public boolean contains(String key) {
                        return map.containsKey(key);
                    }
                }
        );

        Result chained = benchmarkConcurrent(
                "2. FINE-GRAINED HASH SET",
                () -> new SetAdapter() {
                    private final ConcurrentChainedHashSet set =
                            new ConcurrentChainedHashSet();

                    public boolean add(String key) {
                        return set.add(key);
                    }

                    public boolean contains(String key) {
                        return set.contains(key);
                    }
                }
        );

        Result resizable = benchmarkConcurrent(
                "3. RESIZABLE HASH SET",
                () -> new SetAdapter() {
                    private final ResizableConcurrentHashSet set =
                            new ResizableConcurrentHashSet();

                    public boolean add(String key) {
                        return set.add(key);
                    }

                    public boolean contains(String key) {
                        return set.contains(key);
                    }
                }
        );

        Result lockFree = benchmarkConcurrent(
                "4. CAS-BASED HASH SET",
                () -> new SetAdapter() {
                    private final LockFreeHashSet set =
                            new LockFreeHashSet();

                    public boolean add(String key) {
                        return set.add(key);
                    }

                    public boolean contains(String key) {
                        return set.contains(key);
                    }
                }
        );

        System.out.println("\n==================================");
        System.out.println(" FINAL BENCHMARK SUMMARY");
        System.out.println("==================================");

        printResult("JAVA CONCURRENTHASHMAP", concurrentMap);
        printResult("FINE-GRAINED HASH SET", chained);
        printResult("RESIZABLE HASH SET", resizable);
        printResult("CAS-BASED HASH SET", lockFree);

        System.out.println("\nBENCHMARK COMPLETED SUCCESSFULLY");
    }
}
