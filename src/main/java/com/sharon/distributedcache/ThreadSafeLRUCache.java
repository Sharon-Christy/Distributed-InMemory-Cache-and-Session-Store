
package com.sharon.distributedcache;

import java.util.LinkedHashMap;
import java.util.Map;

public class ThreadSafeLRUCache<K, V> {

    private int capacity;

    private LinkedHashMap<K, V> cache;

    public ThreadSafeLRUCache(int capacity) {

        if (capacity <= 0) {
            throw new IllegalArgumentException(
                    "Capacity must be greater than zero"
            );
        }

        this.capacity = capacity;

        // true enables access order
        cache = new LinkedHashMap<K, V>(16, 0.75f, true) {

            @Override
            protected boolean removeEldestEntry(
                    Map.Entry<K, V> eldest) {

                if (size() > ThreadSafeLRUCache.this.capacity) {

                    System.out.println(
                            "Evicted: " + eldest.getKey()
                    );

                    return true;
                }

                return false;
            }
        };
    }

    // Insert or update data
    public synchronized void put(K key, V value) {

        cache.put(key, value);
    }

    // Retrieve data
    public synchronized V get(K key) {

        return cache.get(key);
    }

    // Remove data
    public synchronized void remove(K key) {

        cache.remove(key);
    }

    // Get cache size
    public synchronized int size() {

        return cache.size();
    }

    // Display cache safely
    public synchronized void displayCache() {

        System.out.println("Cache entries:");

        for (Map.Entry<K, V> entry : cache.entrySet()) {

            System.out.println(
                    entry.getKey() + " : " + entry.getValue()
            );
        }
    }
}
