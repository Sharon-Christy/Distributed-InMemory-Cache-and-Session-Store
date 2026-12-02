
package com.sharon.distributedcache;

import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class DistributedCacheNode {

    private String nodeId;

    private ConcurrentHashMap<String, String> cache =
            new ConcurrentHashMap<>();

    private volatile boolean active = true;

    public DistributedCacheNode(String nodeId) {
        this.nodeId = nodeId;
    }

    public void put(String key, String value) {
        if (active) {
            cache.put(key, value);
        }
    }

    public String get(String key) {
        if (active) {
            return cache.get(key);
        }
        return null;
    }

    public void remove(String key) {
        cache.remove(key);
    }

    public int size() {
        return cache.size();
    }

    public boolean isActive() {
        return active;
    }

    public void stopNode() {
        active = false;
    }

    public void startNode() {
        active = true;
    }

    public String getNodeId() {
        return nodeId;
    }

    // Return a copy of all entries stored in this node
    public Map<String, String> getAllEntries() {
        return new HashMap<>(cache);
    }
}
