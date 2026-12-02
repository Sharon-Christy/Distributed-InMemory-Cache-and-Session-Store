
package com.sharon.distributedcache;

import java.util.ArrayList;
import java.util.List;

public class DistributedCacheManager {

    private final List<DistributedCacheNode> nodes =
            new ArrayList<>();

    // Create three cache nodes
    public DistributedCacheManager() {

        nodes.add(new DistributedCacheNode("Node-1"));
        nodes.add(new DistributedCacheNode("Node-2"));
        nodes.add(new DistributedCacheNode("Node-3"));
    }

    // Select node using key hash
    private DistributedCacheNode getNode(String key) {

        int index = Math.floorMod(
                key.hashCode(), nodes.size());

        return nodes.get(index);
    }

    // Store data
    public void put(String key, String value) {

        DistributedCacheNode node = getNode(key);

        System.out.println(
                "Selected node: " + node.getNodeId());

        if (!node.isActive()) {
            System.out.println("ERROR: Node unavailable!");
            return;
        }

        node.put(key, value);
    }

    // Retrieve data
    public String get(String key) {

        DistributedCacheNode node = getNode(key);

        System.out.println(
                "Searching node: " + node.getNodeId());

        if (!node.isActive()) {
            System.out.println(
                    "ERROR: " + node.getNodeId()
                    + " is unavailable!");
            return null;
        }

        return node.get(key);
    }

    // Stop a node using its index
    public void stopNode(int index) {

        nodes.get(index).stopNode();
    }

    // Restart a node using its index
    public void startNode(int index) {

        nodes.get(index).startNode();
    }

    // Display node information
    public void displayNodes() {

        System.out.println("\nNODE INFORMATION");

        for (DistributedCacheNode node : nodes) {

            System.out.println(
                    node.getNodeId()
                    + " | Records: " + node.size()
                    + " | Active: " + node.isActive());
        }
    }

    // Get node by index
    public DistributedCacheNode getNodeByIndex(int index) {

        return nodes.get(index);
    }
}
