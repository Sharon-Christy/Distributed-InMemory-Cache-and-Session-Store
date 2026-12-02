
package com.sharon.distributedcache;

public class Main {

    public static void main(String[] args) {

        System.out.println("================================");
        System.out.println(" DISTRIBUTED IN-MEMORY CACHE");
        System.out.println("================================");

        // Create cache object
        CacheStore cache = new CacheStore();

        // Insert records
        System.out.println("\n1. INSERT OPERATIONS");

        cache.put("user101", "Sharon");
        cache.put("user102", "Priya");
        cache.put("user103", "Anu");

        // Retrieve records
        System.out.println("\n2. SEARCH OPERATIONS");

        System.out.println("user101: " + cache.get("user101"));
        System.out.println("user102: " + cache.get("user102"));

        // Check whether key exists
        System.out.println("\n3. CHECK OPERATION");

        System.out.println(
            "Does user101 exist? " +
            cache.containsKey("user101")
        );

        // Delete a record
        System.out.println("\n4. DELETE OPERATION");

        cache.remove("user102");

        // Display final size
        System.out.println("\n5. CACHE INFORMATION");

        System.out.println("Total records: " + cache.size());

        System.out.println("\nCache operations completed!");
    }
}
