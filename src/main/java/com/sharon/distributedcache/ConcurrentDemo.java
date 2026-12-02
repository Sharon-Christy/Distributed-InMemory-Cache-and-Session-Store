
package com.sharon.distributedcache;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

public class ConcurrentDemo {

    public static void main(String[] args) throws Exception {

        ConcurrentCacheStore cache = new ConcurrentCacheStore();

        // Create 4 worker threads
        ExecutorService executor =
                Executors.newFixedThreadPool(4);

        System.out.println("CONCURRENT CACHE DEMO");
        System.out.println("----------------------");

        // Each thread inserts 1000 records
        for (int t = 1; t <= 4; t++) {

            final int threadNumber = t;

            executor.submit(() -> {

                for (int i = 1; i <= 1000; i++) {

                    String key =
                            "Thread" + threadNumber + "_User" + i;

                    String value =
                            "User_" + i;

                    cache.put(key, value);
                }

                System.out.println(
                        "Thread " + threadNumber +
                        " completed its operations."
                );
            });
        }

        // Stop accepting new tasks
        executor.shutdown();

        // Wait for all threads to finish
        while (!executor.isTerminated()) {
            Thread.sleep(100);
        }

        System.out.println("----------------------");

        System.out.println(
                "Total records inserted: " + cache.size()
        );

        System.out.println(
                "Search Thread1_User500: " +
                cache.get("Thread1_User500")
        );

        System.out.println(
                "Does Thread2_User200 exist? " +
                cache.containsKey("Thread2_User200")
        );

        System.out.println("Concurrent test completed!");
    }
}
