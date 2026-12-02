
package com.sharon.distributedcache;

public class DistributedCacheManagerDemo {

    public static void main(String[] args) {

        DistributedCacheManager manager =
                new DistributedCacheManager();

        System.out.println("THREE NODE DISTRIBUTED CACHE");
        System.out.println("----------------------------");

        // Insert records
        System.out.println("\n1. INSERT DATA");

        manager.put("user101", "Sharon");
        manager.put("user102", "Priya");
        manager.put("user103", "Anu");
        manager.put("user104", "John");
        manager.put("user105", "David");

        // Retrieve records
        System.out.println("\n2. RETRIEVE DATA");

        System.out.println(
                "user101: " + manager.get("user101"));

        System.out.println(
                "user103: " + manager.get("user103"));

        // Display node information
        System.out.println("\n3. DISTRIBUTION");

        manager.displayNodes();
    }
}
