package com.sharon.distributedcache;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class PromotingReplicatedCacheManager {

    private final List<DistributedCacheNode> nodes =
            new ArrayList<>();

    // Stores the current primary node for each key
    private final Map<String, Integer> primaryOwners =
            new HashMap<>();

    // Stores the replica node for each key
    private final Map<String, Integer> replicaOwners =
            new HashMap<>();

    public PromotingReplicatedCacheManager() {

        nodes.add(new DistributedCacheNode("Node-1"));
        nodes.add(new DistributedCacheNode("Node-2"));
        nodes.add(new DistributedCacheNode("Node-3"));
    }

    // Store data in primary and replica
    public void put(String key, String value) {

        int primaryIndex = primaryOwners.getOrDefault(
                key,
                Math.floorMod(key.hashCode(), nodes.size())
        );

        // If primary is inactive, try to promote replica
        if (!nodes.get(primaryIndex).isActive()) {

            Integer replicaIndex = replicaOwners.get(key);

            if (replicaIndex == null ||
                    !nodes.get(replicaIndex).isActive()) {

                System.out.println("No available primary or replica.");
                return;
            }

            primaryIndex = replicaIndex;
            primaryOwners.put(key, primaryIndex);

            System.out.println(
                    "Replica promoted: " +
                    nodes.get(primaryIndex).getNodeId()
            );
        }

        // Find another active node for the replica
        int newReplicaIndex = -1;

        for (int i = 1; i < nodes.size(); i++) {

            int candidate =
                    (primaryIndex + i) % nodes.size();

            if (nodes.get(candidate).isActive()) {
                newReplicaIndex = candidate;
                break;
            }
        }

        if (newReplicaIndex == -1) {

            System.out.println("No available replica node.");
            return;
        }

        nodes.get(primaryIndex).put(key, value);

        nodes.get(newReplicaIndex).put(key, value);

        primaryOwners.put(key, primaryIndex);
        replicaOwners.put(key, newReplicaIndex);

        System.out.println(
                "Primary: " +
                nodes.get(primaryIndex).getNodeId()
        );

        System.out.println(
                "Replica: " +
                nodes.get(newReplicaIndex).getNodeId()
        );
    }

    // Retrieve data and promote replica if primary fails
    public String get(String key) {

        Integer primaryIndex = primaryOwners.get(key);

        if (primaryIndex == null) {
            return null;
        }

        DistributedCacheNode primary = nodes.get(primaryIndex);

        if (primary.isActive()) {

            String value = primary.get(key);

            if (value != null) {
                return value;
            }
        }

        System.out.println("Primary unavailable. Checking replica.");

        Integer replicaIndex = replicaOwners.get(key);

        if (replicaIndex == null) {
            return null;
        }

        DistributedCacheNode replica = nodes.get(replicaIndex);

        if (!replica.isActive()) {
            return null;
        }

        String value = replica.get(key);

        if (value != null) {

            // Promote replica to primary
            primaryOwners.put(key, replicaIndex);

            System.out.println(
                    "Replica promoted to primary: " +
                    replica.getNodeId()
            );

            return value;
        }

        return null;
    }

    // Stop a node
    public void stopNode(int index) {

        nodes.get(index).stopNode();
    }

    // Restart a node
    public void startNode(int index) {

        nodes.get(index).startNode();
    }

    // Display current node information
    public void displayNodes() {

        for (DistributedCacheNode node : nodes) {

            System.out.println(
                    node.getNodeId() +
                    " | Records: " + node.size() +
                    " | Active: " + node.isActive()
            );
        }
    }

    // Get current primary node
    public String getPrimaryNode(String key) {

        Integer index = primaryOwners.get(key);

        if (index == null) {
            return "No primary assigned";
        }

        return nodes.get(index).getNodeId();
    }
}