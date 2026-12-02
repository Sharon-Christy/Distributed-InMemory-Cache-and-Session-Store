
package com.sharon.distributedcache;

import java.util.LinkedHashMap;
import java.util.Map;

public class LRUCache<K, V> extends LinkedHashMap<K, V> {

    private int capacity;

    public LRUCache(int capacity) {

        // Call parent constructor first
        super(16, 0.75f, true);

        // Check capacity
        if (capacity <= 0) {
            throw new IllegalArgumentException(
                    "Capacity must be greater than zero"
            );
        }

        this.capacity = capacity;
    }

    // Remove the least recently used entry
    @Override
    protected boolean removeEldestEntry(
            Map.Entry<K, V> eldest) {

        if (size() > capacity) {

            System.out.println(
                    "Evicted: " + eldest.getKey()
            );

            return true;
        }

        return false;
    }

    // Display cache entries
    public void displayCache() {

        System.out.println("Cache (LRU -> MRU):");

        for (Map.Entry<K, V> entry : entrySet()) {

            System.out.println(
                    entry.getKey() + " : " + entry.getValue()
            );
        }
    }
}
