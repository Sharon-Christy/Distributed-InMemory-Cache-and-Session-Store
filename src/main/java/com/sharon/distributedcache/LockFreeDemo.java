
package com.sharon.distributedcache;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class LockFreeDemo {

    public static void main(String[] args)
            throws InterruptedException {

        LockFreeHashSet set = new LockFreeHashSet();

        ExecutorService executor =
                Executors.newFixedThreadPool(4);

        System.out.println("LOCK-FREE HASH SET DEMO");
        System.out.println("-----------------------");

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

        System.out.println("-----------------------");

        System.out.println(
                "Search User500: " +
                set.contains("Thread1_User500")
        );

        System.out.println(
                "Remove User500: " +
                set.remove("Thread1_User500")
        );

        System.out.println(
                "Search after deletion: " +
                set.contains("Thread1_User500")
        );

        System.out.println("Lock-free test completed!");
    }
}

