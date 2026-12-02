package com.sharon.distributedcache;

import java.util.LinkedHashMap;
import java.util.Map;

public class LRUIntegratedCache {

    private final int capacity;

    private final LinkedHashMap<String, String> cache;

    public LRUIntegratedCache(int capacity) {

        if (capacity <= 0) {
            throw new IllegalArgumentException(
                    "Capacity must be positive"
            );
        }

        this.capacity = capacity;

        // true enables access-order tracking
        cache = new LinkedHashMap<String, String>(
                16, 0.75f, true
        );
    }

    // Insert or update a record
    public synchronized void put(String key, String value) {

        if (!cache.containsKey(key) &&
                cache.size() >= capacity) {

            String oldestKey =
                    cache.keySet().iterator().next();

            cache.remove(oldestKey);

            System.out.println(
                    "LRU EVICTED: " + oldestKey
            );
        }

        cache.put(key, value);

        System.out.println(
                "STORED: " + key + " = " + value
        );
    }

    // Retrieve a record
    public synchronized String get(String key) {

        String value = cache.get(key);

        if (value == null) {

            System.out.println("CACHE MISS: " + key);

        } else {

            System.out.println("CACHE HIT: " + key);
        }

        return value;
    }

    // Remove a record
    public synchronized void remove(String key) {

        cache.remove(key);
    }

    // Return current cache size
    public synchronized int size() {

        return cache.size();
    }

    // Display cache records in LRU order
    public synchronized void display() {

        System.out.println("\nCURRENT CACHE");

        for (Map.Entry<String, String> entry :
                cache.entrySet()) {

            System.out.println(
                    entry.getKey() + " = " +
                    entry.getValue()
            );
        }
    }
}