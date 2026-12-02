
package com.sharon.distributedcache;

public class PersistentCacheDemo {

    public static void main(String[] args) {

        PersistentCache cache = new PersistentCache();

        System.out.println("PERSISTENT CACHE DEMO");
        System.out.println("---------------------");

        // Step 1: Store data
        System.out.println("\n1. INSERT DATA");

        cache.put("user201", "Sharon");
        cache.put("user202", "Priya");

        // Step 2: Retrieve from memory
        System.out.println("\n2. CACHE HIT TEST");

        System.out.println("Result: " + cache.get("user201"));

        // Step 3: Simulate cache miss
        System.out.println("\n3. CACHE MISS TEST");

        PersistentCache newCache = new PersistentCache();

        System.out.println("Result: " + newCache.get("user202"));

        // Step 4: Check memory size
        System.out.println("\n4. MEMORY CACHE SIZE");

        System.out.println("Records: " + newCache.getMemorySize());

        // Step 5: Remove data
        System.out.println("\n5. DELETE DATA");

        newCache.remove("user202");

        System.out.println("After deletion: " + newCache.get("user202"));
    }
}
