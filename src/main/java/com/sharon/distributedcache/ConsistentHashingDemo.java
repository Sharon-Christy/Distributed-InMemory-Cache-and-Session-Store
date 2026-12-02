
package com.sharon.distributedcache;

import java.util.*;

public class ConsistentHashingDemo {

    public static void main(String[] args) {

        System.out.println("CONSISTENT HASHING DEMO");
        System.out.println("-----------------------");

        ConsistentHashingManager manager =
                new ConsistentHashingManager();

        // Step 1: Add three nodes
        System.out.println("\n1. ADD THREE NODES");

        manager.addNode("Node-1");
        manager.addNode("Node-2");
        manager.addNode("Node-3");

        // Step 2: Create sample keys
        List<String> keys = new ArrayList<>();

        for (int i = 1; i <= 20; i++) {
            keys.add("user" + i);
        }

        // Step 3: Find the original node of each key
        System.out.println("\n2. INITIAL KEY DISTRIBUTION");

        Map<String, String> oldMapping = new HashMap<>();

        for (String key : keys) {

            String node =
                    manager.getNodeIdForKey(key);

            oldMapping.put(key, node);

            System.out.println(key + " -> " + node);
        }

        // Step 4: Add one more node
        System.out.println("\n3. ADD A NEW NODE");

        manager.addNode("Node-4");

        // Step 5: Check how many keys moved
        System.out.println("\n4. CHECK KEY MOVEMENT");

        int movedKeys = 0;

        for (String key : keys) {

            String oldNode = oldMapping.get(key);

            String newNode =
                    manager.getNodeIdForKey(key);

            if (!oldNode.equals(newNode)) {
                movedKeys++;
            }

            System.out.println(
                    key + " : " + oldNode +
                    " -> " + newNode
            );
        }

        // Step 6: Display result
        System.out.println("\n5. FINAL RESULT");

        System.out.println("Total keys: " + keys.size());

        System.out.println("Keys moved: " + movedKeys);

        System.out.println(
                "Keys not moved: " +
                (keys.size() - movedKeys)
        );

        System.out.println("\nCONSISTENT HASHING COMPLETED");
    }
}
