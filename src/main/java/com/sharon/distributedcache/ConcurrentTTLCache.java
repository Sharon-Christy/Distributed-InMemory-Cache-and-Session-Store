
package com.sharon.distributedcache;

import java.util.LinkedHashMap;
import java.util.Map;

public class ConcurrentTTLCache<K, V> {

    // Stores value and expiration time
    private static class CacheEntry<V> {

        V value;
        long expiryTime;

        CacheEntry(V value, long ttlMillis) {
            this.value = value;
            this.expiryTime =
                    System.currentTimeMillis() + ttlMillis;
        }

        boolean isExpired() {
            return System.currentTimeMillis() >= expiryTime;
        }
    }

    private final int capacity;

    private final long ttlMillis;

    // Access order is enabled for LRU
    private final LinkedHashMap<K, CacheEntry<V>> cache =
            new LinkedHashMap<>(16, 0.75f, true);

    public ConcurrentTTLCache(int capacity, long ttlMillis) {

        if (capacity <= 0 || ttlMillis <= 0) {
            throw new IllegalArgumentException(
                    "Capacity and TTL must be greater than zero"
            );
        }

        this.capacity = capacity;
        this.ttlMillis = ttlMillis;
    }

    // Insert a record
    public synchronized void put(K key, V value) {

        cleanupExpired();

        cache.put(key, new CacheEntry<>(value, ttlMillis));

        // Apply LRU eviction if capacity is exceeded
        if (cache.size() > capacity) {

            Map.Entry<K, CacheEntry<V>> eldest =
                    cache.entrySet().iterator().next();

            System.out.println(
                    "LRU Evicted: " + eldest.getKey()
            );

            cache.remove(eldest.getKey());
        }
    }

    // Retrieve a record
    public synchronized V get(K key) {

        CacheEntry<V> entry = cache.get(key);

        if (entry == null) {
            return null;
        }

        if (entry.isExpired()) {

            cache.remove(key);

            System.out.println(
                    "TTL Expired: " + key
            );

            return null;
        }

        return entry.value;
    }

    // Remove a record
    public synchronized void remove(K key) {
        cache.remove(key);
    }

    // Remove all expired records
    public synchronized void cleanupExpired() {

        cache.entrySet().removeIf(
                entry -> entry.getValue().isExpired()
        );
    }

    // Return current cache size
    public synchronized int size() {

        cleanupExpired();

        return cache.size();
    }

    // Display remaining records
    public synchronized void displayCache() {

        cleanupExpired();

        System.out.println("Cache contents:");

        for (Map.Entry<K, CacheEntry<V>> entry :
                cache.entrySet()) {

            System.out.println(
                    entry.getKey() + " : " +
                    entry.getValue().value
            );
        }
    }
}
