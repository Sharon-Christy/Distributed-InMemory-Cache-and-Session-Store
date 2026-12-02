
package com.sharon.distributedcache;

import java.util.concurrent.ConcurrentHashMap;

public class ConcurrentCacheStore {

    // Thread-safe key-value storage
    private ConcurrentHashMap<String, String> cache =
            new ConcurrentHashMap<>();

    // Insert data
    public void put(String key, String value) {
        cache.put(key, value);
    }

    // Retrieve data
    public String get(String key) {
        return cache.get(key);
    }

    // Remove data
    public void remove(String key) {
        cache.remove(key);
    }

    // Check key existence
    public boolean containsKey(String key) {
        return cache.containsKey(key);
    }

    // Get total records
    public int size() {
        return cache.size();
    }
}
