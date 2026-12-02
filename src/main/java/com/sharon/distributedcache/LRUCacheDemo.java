
package com.sharon.distributedcache;

public class LRUCacheDemo {

    public static void main(String[] args) {

        System.out.println("LRU CACHE DEMO");
        System.out.println("--------------");

        // Step 1: Create cache with capacity 3
        LRUCache<String, String> cache =
                new LRUCache<>(3);

        // Step 2: Insert three records
        System.out.println("\n1. INSERT THREE USERS");

        cache.put("user101", "Sharon");
        cache.put("user102", "Priya");
        cache.put("user103", "Anu");

        cache.displayCache();

        // Step 3: Access user101
        System.out.println("\n2. ACCESS user101");

        System.out.println(
                "Retrieved: " + cache.get("user101")
        );

        cache.displayCache();

        // Step 4: Insert a new record
        System.out.println("\n3. INSERT user104");

        cache.put("user104", "Rahul");

        // Step 5: Display cache after eviction
        System.out.println("\n4. CACHE AFTER EVICTION");

        cache.displayCache();

        // Step 6: Search for removed and existing users
        System.out.println("\n5. CHECK RECORDS");

        System.out.println(
                "user102: " + cache.get("user102")
        );

        System.out.println(
                "user103: " + cache.get("user103")
        );

        System.out.println(
                "user101: " + cache.get("user101")
        );

        System.out.println("\nLRU CACHE COMPLETED");
    }
}
