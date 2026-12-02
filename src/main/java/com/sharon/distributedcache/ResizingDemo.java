
package com.sharon.distributedcache;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class ResizingDemo {

    public static void main(String[] args)
            throws InterruptedException {

        ResizableConcurrentHashSet set =
                new ResizableConcurrentHashSet();

        ExecutorService executor =
                Executors.newFixedThreadPool(4);

        System.out.println("DYNAMIC RESIZING DEMO");
        System.out.println("---------------------");

        System.out.println(
                "Initial capacity: " + set.getCapacity()
        );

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

        System.out.println("---------------------");

        System.out.println("Total elements: " + set.size());

        System.out.println(
                "Final capacity: " + set.getCapacity()
        );

        System.out.println(
                "Search User500: " +
                set.contains("Thread1_User500")
        );

        System.out.println("Resizing test completed!");
    }
}
