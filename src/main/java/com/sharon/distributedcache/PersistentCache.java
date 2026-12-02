
package com.sharon.distributedcache;

import java.util.concurrent.ConcurrentHashMap;

public class PersistentCache {

    private final ConcurrentHashMap<String, String> memoryCache;
    private final CachePersistence database;

    public PersistentCache() {

        memoryCache = new ConcurrentHashMap<>();
        database = new CachePersistence();

        // Ensure SQLite table exists before operations
        CacheDatabase.createTable();
    }

    // Store in SQLite and memory
    public void put(String key, String value) {

        database.save(key, value);

        memoryCache.put(key, value);

        System.out.println("Data stored successfully!");
    }

    // Retrieve from memory or SQLite
    public String get(String key) {

        String value = memoryCache.get(key);

        if (value != null) {

            System.out.println("CACHE HIT: Found in memory");

            return value;
        }

        System.out.println("CACHE MISS: Searching SQLite");

        value = database.get(key);

        if (value != null) {

            memoryCache.put(key, value);

            System.out.println("Loaded data from SQLite into memory");
        }

        return value;
    }

    // Delete from SQLite and memory
    public void remove(String key) {

        database.delete(key);

        memoryCache.remove(key);

        System.out.println("Data removed successfully!");
    }

    public int getMemorySize() {

        return memoryCache.size();
    }
}
