
package com.sharon.distributedcache;

import java.util.HashMap;
import java.util.Map;

public class CacheStore {

    // Create an in-memory key-value storage
    private Map<String, String> cache = new HashMap<>();

    // 1. Insert data into cache
    public void put(String key, String value) {
        cache.put(key, value);
        System.out.println("Inserted: " + key + " = " + value);
    }

    // 2. Retrieve data from cache
    public String get(String key) {
        return cache.get(key);
    }

    // 3. Delete data from cache
    public void remove(String key) {
        cache.remove(key);
        System.out.println("Removed: " + key);
    }

    // 4. Check whether a key exists
    public boolean containsKey(String key) {
        return cache.containsKey(key);
    }

    // 5. Display total number of records
    public int size() {
        return cache.size();
    }
}
