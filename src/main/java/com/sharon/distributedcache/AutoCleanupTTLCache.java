
package com.sharon.distributedcache;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;

public class AutoCleanupTTLCache {

    // Stores cache entries
    private final ConcurrentHashMap<String, CacheEntry> cache =
            new ConcurrentHashMap<>();

    // Background cleanup scheduler
    private final ScheduledExecutorService scheduler =
            Executors.newSingleThreadScheduledExecutor();

    // Cache entry with expiry time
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

    // Constructor starts automatic cleanup
    public AutoCleanupTTLCache() {

        scheduler.scheduleAtFixedRate(
                this::cleanup,
                2,
                2,
                TimeUnit.SECONDS
        );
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

    // Retrieve data
    public String get(String key) {

        CacheEntry entry = cache.get(key);

        if (entry == null) {
            return null;
        }

        if (entry.isExpired()) {

            cache.remove(key, entry);

            return null;
        }

        return entry.value;
    }

    // Background cleanup method
    private void cleanup() {

        int removed = 0;

        for (var entry : cache.entrySet()) {

            if (entry.getValue().isExpired()) {

                if (cache.remove(entry.getKey(), entry.getValue())) {
                    removed++;
                }
            }
        }

        if (removed > 0) {

            System.out.println(
                    "Background cleanup removed " +
                    removed + " expired entries.");
        }
    }

    // Get current cache size
    public int size() {

        return cache.size();
    }

    // Stop background thread
    public void shutdown() {

        scheduler.shutdown();
    }
}
