
package com.sharon.distributedcache;

public class IntegratedCacheDemo {

    public static void main(String[] args) {

        System.out.println("DISTRIBUTED CACHE SYSTEM");
        System.out.println("========================");

        // Step 1: Create integrated system
        IntegratedCacheSystem system =
                new IntegratedCacheSystem();

        // Step 2: Store user records
        System.out.println("\n1. STORE USER RECORDS");

        system.put("integrated-user101", "Sharon");
        system.put("integrated-user102", "Priya");
        system.put("integrated-user103", "Anu");

        // Step 3: Display node information
        System.out.println("\n2. DISPLAY DISTRIBUTED NODES");

        system.displayNodes();

        // Step 4: Retrieve records
        System.out.println("\n3. RETRIEVE USER RECORDS");

        System.out.println(
                "User 101: " +
                system.get("integrated-user101")
        );

        System.out.println(
                "User 102: " +
                system.get("integrated-user102")
        );

        System.out.println(
                "User 103: " +
                system.get("integrated-user103")
        );

        // Step 5: Display cache status
        System.out.println("\n4. CACHE STATUS");

        system.displayCacheStatus();

        System.out.println("\nINTEGRATED SYSTEM COMPLETED");
    }
}
