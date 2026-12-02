
package com.sharon.distributedcache;

import java.util.concurrent.ConcurrentHashMap;

public class TTLCache {

    // Stores cache values and their expiry times
    private final ConcurrentHashMap<String, CacheEntry> cache =
            new ConcurrentHashMap<>();

    // Stores value and expiry time
    private static class CacheEntry {

        String value;
        long expiryTime;

        CacheEntry(String value, long ttlMillis) {

            this.value = value;

            this.expiryTime =
                    System.currentTimeMillis() + ttlMillis;
        }

        boolean isExpired() {

            return System.currentTimeMillis() >= expiryTime;
        }
    }

    // Insert data with TTL
    public void put(String key, String value, long ttlMillis) {

        if (ttlMillis <= 0) {
            throw new IllegalArgumentException(
                    "TTL must be greater than zero");
        }

        cache.put(key, new CacheEntry(value, ttlMillis));

        System.out.println("Stored: " + key);
    }

    // Retrieve data only if it has not expired
    public String get(String key) {

        CacheEntry entry = cache.get(key);

        if (entry == null) {

            System.out.println("Cache miss!");

            return null;
        }

        if (entry.isExpired()) {

            cache.remove(key, entry);

            System.out.println("Cache entry expired!");

            return null;
        }

        System.out.println("Cache hit!");

        return entry.value;
    }

    // Remove an entry
    public void remove(String key) {

        cache.remove(key);

        System.out.println("Entry removed!");
    }

    // Return number of entries
    public int size() {

        return cache.size();
    }
}
