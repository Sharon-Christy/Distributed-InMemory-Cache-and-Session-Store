
package com.sharon.distributedcache;

import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.locks.ReentrantLock;
import java.util.concurrent.atomic.AtomicInteger;

public class ConcurrentChainedHashSet {

    private final int capacity = 10;

    // Array of buckets
    private final Set<String>[] buckets;

    // Separate lock for each bucket
    private final ReentrantLock[] locks;

    // Thread-safe element counter
    private final AtomicInteger size = new AtomicInteger(0);

    @SuppressWarnings("unchecked")
    public ConcurrentChainedHashSet() {

        buckets = new HashSet[capacity];
        locks = new ReentrantLock[capacity];

        for (int i = 0; i < capacity; i++) {
            buckets[i] = new HashSet<>();
            locks[i] = new ReentrantLock();
        }
    }

    // Calculate bucket index
    private int getIndex(String key) {
        return Math.floorMod(key.hashCode(), capacity);
    }

    // Insert an element
    public boolean add(String key) {

        int index = getIndex(key);

        locks[index].lock();

        try {
            boolean added = buckets[index].add(key);

            if (added) {
                size.incrementAndGet();
            }

            return added;

        } finally {
            locks[index].unlock();
        }
    }

    // Search for an element
    public boolean contains(String key) {

        int index = getIndex(key);

        locks[index].lock();

        try {
            return buckets[index].contains(key);

        } finally {
            locks[index].unlock();
        }
    }

    // Remove an element
    public boolean remove(String key) {

        int index = getIndex(key);

        locks[index].lock();

        try {
            boolean removed = buckets[index].remove(key);

            if (removed) {
                size.decrementAndGet();
            }

            return removed;

        } finally {
            locks[index].unlock();
        }
    }

    // Return total number of elements
    public int size() {
        return size.get();
    }
}
