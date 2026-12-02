
package com.sharon.distributedcache;

public class ReplicationDemo {

    public static void main(String[] args) {

        ReplicatedCacheManager manager =
                new ReplicatedCacheManager();

        System.out.println("DATA REPLICATION DEMO");
        System.out.println("---------------------");

        // Step 1: Store data
        System.out.println("\n1. STORE DATA");

        manager.put("user101", "Sharon");

        // Step 2: Display nodes
        System.out.println("\n2. NODE INFORMATION");

        manager.displayNodes();

        // Step 3: Stop primary node
        System.out.println("\n3. PRIMARY NODE FAILURE");

        manager.stopNode(1);

        // Step 4: Retrieve replicated data
        System.out.println("\n4. RETRIEVE AFTER FAILURE");

        System.out.println(
                "user101: " + manager.get("user101"));

        System.out.println("\nREPLICATION TEST COMPLETED!");
    }
}
