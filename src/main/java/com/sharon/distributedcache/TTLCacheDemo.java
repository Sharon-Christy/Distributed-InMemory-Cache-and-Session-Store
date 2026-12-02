
package com.sharon.distributedcache;

public class TTLCacheDemo {

    public static void main(String[] args)
            throws InterruptedException {

        TTLCache cache = new TTLCache();

        System.out.println("TTL CACHE DEMO");
        System.out.println("---------------");

        // Step 1: Insert data with 5-second TTL
        System.out.println("\n1. INSERT DATA");

        cache.put("user101", "Sharon", 5000);

        // Step 2: Retrieve before expiry
        System.out.println("\n2. BEFORE EXPIRY");

        System.out.println("Value: " + cache.get("user101"));

        // Step 3: Wait for 6 seconds
        System.out.println("\n3. WAITING FOR EXPIRY");

        Thread.sleep(6000);

        // Step 4: Retrieve after expiry
        System.out.println("\n4. AFTER EXPIRY");

        System.out.println("Value: " + cache.get("user101"));

        // Step 5: Display cache size
        System.out.println("\n5. CACHE SIZE");

        System.out.println("Total entries: " + cache.size());
    }
}
