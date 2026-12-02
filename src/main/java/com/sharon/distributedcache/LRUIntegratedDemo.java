package com.sharon.distributedcache;

public class LRUIntegratedDemo {

    public static void main(String[] args) {

        LRUIntegratedCache cache =
                new LRUIntegratedCache(3);

        System.out.println("INTEGRATED LRU CACHE TEST");
        System.out.println("=========================");

        // Step 1: Insert three records
        System.out.println("\n1. INSERT RECORDS");

        cache.put("user101", "Sharon");
        cache.put("user102", "Priya");
        cache.put("user103", "Anu");

        cache.display();

        // Step 2: Access user101
        System.out.println("\n2. ACCESS USER101");

        cache.get("user101");

        cache.display();

        // Step 3: Insert fourth record
        System.out.println("\n3. INSERT USER104");

        cache.put("user104", "Divya");

        cache.display();

        // Step 4: Check evicted record
        System.out.println("\n4. CHECK EVICTION");

        cache.get("user102");

        // Step 5: Final size
        System.out.println("\n5. FINAL CACHE SIZE");

        System.out.println(
                "Cache size: " + cache.size()
        );

        System.out.println("\nLRU INTEGRATION TEST COMPLETED");
    }
}