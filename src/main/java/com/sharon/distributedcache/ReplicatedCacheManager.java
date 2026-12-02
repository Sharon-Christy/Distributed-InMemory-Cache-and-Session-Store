
package com.sharon.distributedcache;

import java.util.ArrayList;
import java.util.List;

public class ReplicatedCacheManager {

    private final List<DistributedCacheNode> nodes =
            new ArrayList<>();

    // Create three nodes
    public ReplicatedCacheManager() {

        nodes.add(new DistributedCacheNode("Node-1"));
        nodes.add(new DistributedCacheNode("Node-2"));
        nodes.add(new DistributedCacheNode("Node-3"));
    }

    // Select primary node using hash
    private int getPrimaryIndex(String key) {

        return Math.floorMod(
                key.hashCode(), nodes.size());
    }

    // Store data in primary and replica nodes
    public void put(String key, String value) {

        int primaryIndex = getPrimaryIndex(key);

        int replicaIndex =
                (primaryIndex + 1) % nodes.size();

        DistributedCacheNode primary =
                nodes.get(primaryIndex);

        DistributedCacheNode replica =
                nodes.get(replicaIndex);

        System.out.println(
                "Primary: " + primary.getNodeId());

        if (primary.isActive()) {

            primary.put(key, value);

        } else {

            System.out.println("Primary node unavailable!");
        }

        System.out.println(
                "Replica: " + replica.getNodeId());

        if (replica.isActive()) {

            replica.put(key, value);

        } else {

            System.out.println("Replica node unavailable!");
        }
    }

    // Retrieve data from primary or replica
    public String get(String key) {

        int primaryIndex = getPrimaryIndex(key);

        int replicaIndex =
                (primaryIndex + 1) % nodes.size();

        DistributedCacheNode primary =
                nodes.get(primaryIndex);

        DistributedCacheNode replica =
                nodes.get(replicaIndex);

        if (primary.isActive()) {

            String value = primary.get(key);

            if (value != null) {
                System.out.println(
                        "Retrieved from " + primary.getNodeId());

                return value;
            }
        }

        System.out.println("Primary unavailable or data missing.");

        if (replica.isActive()) {

            String value = replica.get(key);

            if (value != null) {

                System.out.println(
                        "Retrieved from replica: "
                        + replica.getNodeId());

                return value;
            }
        }

        System.out.println("Data unavailable!");

        return null;
    }

    // Stop a node
    public void stopNode(int index) {

        nodes.get(index).stopNode();
    }

    // Display all nodes
    public void displayNodes() {

        for (DistributedCacheNode node : nodes) {

            System.out.println(
                    node.getNodeId()
                    + " | Records: " + node.size()
                    + " | Active: " + node.isActive());
        }
    }
}
