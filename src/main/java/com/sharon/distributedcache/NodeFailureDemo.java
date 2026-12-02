
package com.sharon.distributedcache;

public class NodeFailureDemo {

    public static void main(String[] args) {

        DistributedCacheManager manager =
                new DistributedCacheManager();

        System.out.println("NODE FAILURE AND RECOVERY DEMO");
        System.out.println("--------------------------------");

        // Step 1: Insert data
        System.out.println("\n1. STORE DATA");

        manager.put("user101", "Sharon");
        manager.put("user102", "Priya");

        // Step 2: Display nodes
        System.out.println("\n2. INITIAL NODE STATUS");

        manager.displayNodes();

        // Step 3: Stop Node-2
        System.out.println("\n3. SIMULATE NODE FAILURE");

        manager.stopNode(1);

        // Step 4: Try retrieving data
        System.out.println("\n4. ACCESS DURING FAILURE");

        System.out.println(
                "user101: " + manager.get("user101"));

        // Step 5: Restart Node-2
        System.out.println("\n5. RESTART NODE");

        manager.startNode(1);

        // Step 6: Retrieve data again
        System.out.println("\n6. VERIFY RECOVERY");

        System.out.println(
                "user101: " + manager.get("user101"));

        // Step 7: Final node status
        System.out.println("\n7. FINAL NODE STATUS");

        manager.displayNodes();
    }
}
