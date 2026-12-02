
package com.sharon.distributedcache;

import java.util.*;

public class ConsistentHashingManager {

    private TreeMap<Long, DistributedCacheNode> ring =
            new TreeMap<>();

    private List<DistributedCacheNode> nodes =
            new ArrayList<>();

    private static final int VIRTUAL_NODES = 100;

    // Generate a hash value
    private long hash(String value) {

        long hash = 0xcbf29ce484222325L;

        for (char c : value.toCharArray()) {
            hash ^= c;
            hash *= 0x100000001b3L;
        }

        return hash;
    }

    // Add a node and create its virtual nodes
    public void addNode(String nodeId) {

        DistributedCacheNode node =
                new DistributedCacheNode(nodeId);

        nodes.add(node);

        for (int i = 0; i < VIRTUAL_NODES; i++) {

            String virtualNodeId = nodeId + "-VN-" + i;

            long position = hash(virtualNodeId);

            while (ring.containsKey(position)) {
                position++;
            }

            ring.put(position, node);
        }

        System.out.println(nodeId + " added to the ring.");
    }

    // Find the correct node for a key
    public DistributedCacheNode getNode(String key) {

        if (ring.isEmpty()) {
            return null;
        }

        long keyPosition = hash(key);

        Map.Entry<Long, DistributedCacheNode> entry =
                ring.ceilingEntry(keyPosition);

        if (entry == null) {
            entry = ring.firstEntry();
        }

        return entry.getValue();
    }

    // Find the node name for a key
    public String getNodeIdForKey(String key) {
        return getNode(key).getNodeId();
    }

    // Store data
    public void put(String key, String value) {

        DistributedCacheNode node = getNode(key);

        node.put(key, value);

        System.out.println(
                key + " stored in " + node.getNodeId()
        );
    }

    // Retrieve data
    public String get(String key) {

        DistributedCacheNode node = getNode(key);

        return node.get(key);
    }

    // Add a node and migrate data to new owners
    public int addNodeWithMigration(String nodeId) {

        // Step 1: Collect existing data from all nodes
        Map<DistributedCacheNode, Map<String, String>> oldData =
                new HashMap<>();

        for (DistributedCacheNode node : nodes) {
            oldData.put(node, node.getAllEntries());
        }

        // Step 2: Add the new node to the hash ring
        addNode(nodeId);

        int movedKeys = 0;

        // Step 3: Check every old entry
        for (Map.Entry<DistributedCacheNode,
                Map<String, String>> nodeEntry :
                oldData.entrySet()) {

            DistributedCacheNode oldNode = nodeEntry.getKey();

            Map<String, String> entries = nodeEntry.getValue();

            for (Map.Entry<String, String> data :
                    entries.entrySet()) {

                String key = data.getKey();
                String value = data.getValue();

                // Find the new owner
                DistributedCacheNode newNode = getNode(key);

                // Step 4: Move data if the owner changed
                if (oldNode != newNode) {

                    newNode.put(key, value);

                    oldNode.remove(key);

                    movedKeys++;
                }
            }
        }

        return movedKeys;
    }

    // Display node information
    public void displayNodes() {

        for (DistributedCacheNode node : nodes) {

            System.out.println(
                    node.getNodeId() +
                    " | Records: " + node.size()
            );
        }
    }
}
