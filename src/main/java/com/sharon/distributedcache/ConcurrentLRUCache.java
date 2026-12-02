
package com.sharon.distributedcache;

import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import java.util.Map;

public class ConcurrentLRUCache<K, V> {

    // Stores key-value entries
    private ConcurrentHashMap<K, CacheEntry<V>> cache =
            new ConcurrentHashMap<>();

    private int capacity;

    // Generates an increasing access number
    private AtomicLong counter = new AtomicLong(0);

    // Stores value and last access number
    private static class CacheEntry<V> {

        V value;
        volatile long lastAccess;

        CacheEntry(V value, long lastAccess) {
            this.value = value;
            this.lastAccess = lastAccess;
        }
    }

    public ConcurrentLRUCache(int capacity) {

        if (capacity <= 0) {
            throw new IllegalArgumentException(
                    "Capacity must be greater than zero"
            );
        }

        this.capacity = capacity;
    }

    // Insert or update a record
    public void put(K key, V value) {

        long accessNumber = counter.incrementAndGet();

        CacheEntry<V> entry =
                new CacheEntry<>(value, accessNumber);

        cache.put(key, entry);

        evictIfRequired();
    }

    // Retrieve a record and update its access time
    public V get(K key) {

        CacheEntry<V> entry = cache.get(key);

        if (entry == null) {
            return null;
        }

        entry.lastAccess = counter.incrementAndGet();

        return entry.value;
    }

    // Remove a record
    public void remove(K key) {
        cache.remove(key);
    }

    // Return current cache size
    public int size() {
        return cache.size();
    }

    // Remove least recently accessed records if full
    private synchronized void evictIfRequired() {

        while (cache.size() > capacity) {

            K leastRecentlyUsedKey = null;

            CacheEntry<V> leastRecentlyUsedEntry = null;

            long oldestAccess = Long.MAX_VALUE;

            // Find the entry with the oldest access number
            for (Map.Entry<K, CacheEntry<V>> item :
                    cache.entrySet()) {

                CacheEntry<V> entry = item.getValue();

                if (entry.lastAccess < oldestAccess) {

                    oldestAccess = entry.lastAccess;

                    leastRecentlyUsedKey = item.getKey();

                    leastRecentlyUsedEntry = entry;
                }
            }

            if (leastRecentlyUsedEntry != null) {

                // Remove only if the entry has not been replaced
                boolean removed = cache.remove(
                        leastRecentlyUsedKey,
                        leastRecentlyUsedEntry
                );

                if (removed) {
                    System.out.println(
                            "Evicted: " + leastRecentlyUsedKey
                    );
                }
            }
        }
    }

    // Display cache records
    public void displayCache() {

        System.out.println("Cache contents:");

        for (Map.Entry<K, CacheEntry<V>> item :
                cache.entrySet()) {

            System.out.println(
                    item.getKey() + " : " +
                    item.getValue().value
            );
        }
    }
}
