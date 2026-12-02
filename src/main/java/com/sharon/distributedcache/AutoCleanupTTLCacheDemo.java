
package com.sharon.distributedcache;

public class AutoCleanupTTLCacheDemo {

    public static void main(String[] args)
            throws InterruptedException {

        AutoCleanupTTLCache cache =
                new AutoCleanupTTLCache();

        try {

            System.out.println("AUTOMATIC TTL CLEANUP DEMO");
            System.out.println("--------------------------");

            // Insert two records with 3-second TTL
            System.out.println("\n1. INSERT DATA");

            cache.put("user101", "Sharon", 3000);
            cache.put("user102", "Priya", 3000);

            System.out.println(
                    "Initial cache size: " + cache.size());

            // Wait for expiry and background cleanup
            System.out.println("\n2. WAITING FOR EXPIRY");

            Thread.sleep(6000);

            // Check cache after cleanup
            System.out.println("\n3. AFTER AUTOMATIC CLEANUP");

            System.out.println(
                    "Cache size: " + cache.size());

            System.out.println(
                    "user101: " + cache.get("user101"));

            System.out.println(
                    "user102: " + cache.get("user102"));

        } finally {

            // Stop background thread
            cache.shutdown();
        }
    }
}
