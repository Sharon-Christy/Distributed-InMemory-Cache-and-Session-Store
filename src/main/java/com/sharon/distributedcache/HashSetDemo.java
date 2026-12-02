
package com.sharon.distributedcache;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class HashSetDemo {

    public static void main(String[] args)
            throws InterruptedException {

        ConcurrentChainedHashSet set =
                new ConcurrentChainedHashSet();

        ExecutorService executor =
                Executors.newFixedThreadPool(4);

        System.out.println("CONCURRENT HASH SET DEMO");
        System.out.println("------------------------");

        // Four threads insert 1000 elements each
        for (int t = 1; t <= 4; t++) {

            final int threadNumber = t;

            executor.submit(() -> {

                for (int i = 1; i <= 1000; i++) {

                    String key =
                            "Thread" + threadNumber + "_User" + i;

                    set.add(key);
                }

                System.out.println(
                        "Thread " + threadNumber + " completed."
                );
            });
        }

        executor.shutdown();

        while (!executor.isTerminated()) {
            Thread.sleep(100);
        }

        System.out.println("------------------------");

        System.out.println("Total elements: " + set.size());

        System.out.println(
                "Search User500: " +
                set.contains("Thread1_User500")
        );

        System.out.println(
                "Remove User500: " +
                set.remove("Thread1_User500")
        );

        System.out.println("Final size: " + set.size());

        System.out.println("Hash set test completed!");
    }
}
