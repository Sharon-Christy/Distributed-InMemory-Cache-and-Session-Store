
package com.sharon.distributedcache;

import java.util.concurrent.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.ArrayList;
import java.util.List;

public class LockFreeValidationDemo {

    public static void main(String[] args)
            throws InterruptedException, ExecutionException {

        LockFreeHashSet set = new LockFreeHashSet();

        ExecutorService executor =
                Executors.newFixedThreadPool(8);

        System.out.println("LOCK-FREE VALIDATION TEST");
        System.out.println("=========================");

        // TEST 1: Concurrent duplicate insertion

        System.out.println("\n1. DUPLICATE INSERTION TEST");

        AtomicInteger successfulAdds = new AtomicInteger(0);

        List<Future<?>> addTasks = new ArrayList<>();

        for (int t = 1; t <= 8; t++) {

            Future<?> task = executor.submit(() -> {

                for (int i = 1; i <= 1000; i++) {

                    if (set.add("User" + i)) {
                        successfulAdds.incrementAndGet();
                    }
                }
            });

            addTasks.add(task);
        }

        for (Future<?> task : addTasks) {
            task.get();
        }

        System.out.println(
                "Successful insertions: " +
                successfulAdds.get()
        );

        System.out.println(
                "Expected unique elements: 1000"
        );

        // TEST 2: Collision handling

        System.out.println("\n2. COLLISION TEST");

        System.out.println(
                "Aa and BB hash codes equal: " +
                ("Aa".hashCode() == "BB".hashCode())
        );

        System.out.println("Insert Aa: " + set.add("Aa"));
        System.out.println("Insert BB: " + set.add("BB"));

        System.out.println("Search Aa: " + set.contains("Aa"));
        System.out.println("Search BB: " + set.contains("BB"));

        // TEST 3: Concurrent deletion

        System.out.println("\n3. CONCURRENT DELETION TEST");

        AtomicInteger successfulRemoves =
                new AtomicInteger(0);

        List<Future<?>> removeTasks = new ArrayList<>();

        for (int t = 1; t <= 8; t++) {

            Future<?> task = executor.submit(() -> {

                for (int i = 1; i <= 1000; i++) {

                    if (set.remove("User" + i)) {
                        successfulRemoves.incrementAndGet();
                    }
                }
            });

            removeTasks.add(task);
        }

        for (Future<?> task : removeTasks) {
            task.get();
        }

        System.out.println(
                "Successful deletions: " +
                successfulRemoves.get()
        );

        System.out.println(
                "Expected successful deletions: 1000"
        );

        System.out.println(
                "Aa still exists: " + set.contains("Aa")
        );

        System.out.println(
                "BB still exists: " + set.contains("BB")
        );

        executor.shutdown();

        System.out.println("\n=========================");
        System.out.println("VALIDATION TEST COMPLETED");
    }
}
