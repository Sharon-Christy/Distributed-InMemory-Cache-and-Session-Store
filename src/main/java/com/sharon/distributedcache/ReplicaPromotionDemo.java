package com.sharon.distributedcache;

public class ReplicaPromotionDemo {

    public static void main(String[] args) {

        PromotingReplicatedCacheManager manager =
                new PromotingReplicatedCacheManager();

        String key = "user101";
        String value = "Sharon";

        System.out.println("AUTOMATIC REPLICA PROMOTION");
        System.out.println("===========================");

        // Step 1: Store data
        System.out.println("\n1. STORE DATA");

        manager.put(key, value);

        String originalPrimary =
                manager.getPrimaryNode(key);

        System.out.println(
                "Original primary: " + originalPrimary
        );

        // Step 2: Display nodes
        System.out.println("\n2. BEFORE FAILURE");

        manager.displayNodes();

        // Step 3: Stop primary
        System.out.println("\n3. STOP PRIMARY NODE");

        int primaryIndex =
                Integer.parseInt(
                        originalPrimary.replace("Node-", "")
                ) - 1;

        manager.stopNode(primaryIndex);

        manager.displayNodes();

        // Step 4: Retrieve data
        System.out.println("\n4. RETRIEVE AFTER FAILURE");

        String result = manager.get(key);

        System.out.println("Retrieved value: " + result);

        // Step 5: Check promotion
        System.out.println("\n5. CHECK NEW PRIMARY");

        System.out.println(
                "New primary: " +
                manager.getPrimaryNode(key)
        );

        // Step 6: Write new data after promotion
        System.out.println("\n6. WRITE AFTER PROMOTION");

        manager.put(key, "Sharon Updated");

        // Step 7: Verify updated data
        System.out.println("\n7. VERIFY UPDATED DATA");

        System.out.println(
                "Retrieved value: " + manager.get(key)
        );

        System.out.println("\nFINAL NODE STATUS");

        manager.displayNodes();

        System.out.println(
                "\nREPLICA PROMOTION TEST COMPLETED"
        );
    }
}