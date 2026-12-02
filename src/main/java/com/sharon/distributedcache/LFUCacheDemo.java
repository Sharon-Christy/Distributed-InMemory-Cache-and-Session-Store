package com.sharon.distributedcache;

public class LFUCacheDemo {

    public static void main(String[] args) {

        System.out.println("LFU CACHE DEMO");
        System.out.println("--------------");

        // Step 1: Create cache with capacity 3
        LFUCache<String, String> cache =
                new LFUCache<>(3);

        // Step 2: Insert three users
        System.out.println("\n1. INSERT THREE USERS");

        cache.put("user101", "Sharon");
        cache.put("user102", "Priya");
        cache.put("user103", "Anu");

        cache.displayCache();

        // Step 3: Access user101 twice
        System.out.println("\n2. ACCESS user101 TWICE");

        cache.get("user101");
        cache.get("user101");

        // Step 4: Access user102 once
        System.out.println("\n3. ACCESS user102 ONCE");

        cache.get("user102");

        cache.displayCache();

        // Step 5: Insert a new user
        System.out.println("\n4. INSERT user104");

        cache.put("user104", "Rahul");

        // Step 6: Display final cache
        System.out.println("\n5. CACHE AFTER EVICTION");

        cache.displayCache();

        // Step 7: Check records
        System.out.println("\n6. CHECK RECORDS");

        System.out.println(
                "user101: " + cache.get("user101")
        );

        System.out.println(
                "user102: " + cache.get("user102")
        );

        System.out.println(
                "user103: " + cache.get("user103")
        );

        System.out.println(
                "user104: " + cache.get("user104")
        );

        System.out.println("\nLFU CACHE COMPLETED");
    }
}