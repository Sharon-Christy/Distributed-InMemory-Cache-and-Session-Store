package com.sharon.distributedcache;

public class ReplicaFailureDemo {

    public static void main(String[] args) {

        ReplicatedCacheManager manager =
                new ReplicatedCacheManager();

        String key = "failure-user101";
        String value = "Sharon";

        System.out.println("PRIMARY NODE FAILURE TEST");
        System.out.println("=========================");

        // Step 1: Store data
        System.out.println("\n1. STORE DATA");

        manager.put(key, value);

        // Calculate primary node index
        int primaryIndex =
                Math.floorMod(key.hashCode(), 3);

        System.out.println(
                "Primary node index: " + primaryIndex
        );

        // Step 2: Display nodes
        System.out.println("\n2. NODE STATUS BEFORE FAILURE");

        manager.displayNodes();

        // Step 3: Stop primary node
        System.out.println("\n3. SIMULATE PRIMARY FAILURE");

        manager.stopNode(primaryIndex);

        manager.displayNodes();

        // Step 4: Retrieve data
        System.out.println("\n4. RETRIEVE DATA AFTER FAILURE");

        String result = manager.get(key);

        System.out.println(
                "Retrieved value: " + result
        );

        if (value.equals(result)) {

            System.out.println(
                    "REPLICA FAILOVER SUCCESSFUL!"
            );

        } else {

            System.out.println(
                    "REPLICA FAILOVER FAILED!"
            );
        }

        System.out.println(
                "\nPRIMARY NODE FAILURE TEST COMPLETED"
        );
    }
}