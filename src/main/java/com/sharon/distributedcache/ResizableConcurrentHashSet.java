
package com.sharon.distributedcache;

import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.locks.ReentrantLock;
import java.util.concurrent.locks.ReentrantReadWriteLock;

public class ResizableConcurrentHashSet {

    private int capacity = 10;

    private final double loadFactor = 0.75;

    private Set<String>[] buckets;

    private ReentrantLock[] locks;

    private final AtomicInteger size = new AtomicInteger(0);

    // Controls access during resizing
    private final ReentrantReadWriteLock tableLock =
            new ReentrantReadWriteLock();

    @SuppressWarnings("unchecked")
    public ResizableConcurrentHashSet() {

        buckets = new HashSet[capacity];
        locks = new ReentrantLock[capacity];

        for (int i = 0; i < capacity; i++) {
            buckets[i] = new HashSet<>();
            locks[i] = new ReentrantLock();
        }
    }

    private int getIndex(String key) {
        return Math.floorMod(key.hashCode(), capacity);
    }

    // Insert element
    public boolean add(String key) {

        boolean added = false;

        tableLock.readLock().lock();

        try {

            int index = getIndex(key);

            locks[index].lock();

            try {
                added = buckets[index].add(key);

                if (added) {
                    size.incrementAndGet();
                }

            } finally {
                locks[index].unlock();
            }

        } finally {
            tableLock.readLock().unlock();
        }

        // Check whether resizing is required
        if (added) {
            resizeIfNeeded();
        }

        return added;
    }

    // Search element
    public boolean contains(String key) {

        tableLock.readLock().lock();

        try {

            int index = getIndex(key);

            locks[index].lock();

            try {
                return buckets[index].contains(key);

            } finally {
                locks[index].unlock();
            }

        } finally {
            tableLock.readLock().unlock();
        }
    }

    // Remove element
    public boolean remove(String key) {

        tableLock.readLock().lock();

        try {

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

        } finally {
            tableLock.readLock().unlock();
        }
    }

    // Resize when load factor is exceeded
    @SuppressWarnings("unchecked")
    private void resizeIfNeeded() {

        tableLock.writeLock().lock();

        try {

            if (size.get() <= capacity * loadFactor) {
                return;
            }

            int newCapacity = capacity * 2;

            Set<String>[] newBuckets = new HashSet[newCapacity];

            ReentrantLock[] newLocks =
                    new ReentrantLock[newCapacity];

            for (int i = 0; i < newCapacity; i++) {
                newBuckets[i] = new HashSet<>();
                newLocks[i] = new ReentrantLock();
            }

            // Rehash existing elements
            for (int i = 0; i < capacity; i++) {

                for (String key : buckets[i]) {

                    int newIndex =
                            Math.floorMod(key.hashCode(), newCapacity);

                    newBuckets[newIndex].add(key);
                }
            }

            buckets = newBuckets;
            locks = newLocks;
            capacity = newCapacity;

            System.out.println(
                    "Resized hash table to " + capacity + " buckets."
            );

        } finally {
            tableLock.writeLock().unlock();
        }
    }

    public int size() {
        return size.get();
    }

    public int getCapacity() {
        tableLock.readLock().lock();

        try {
            return capacity;
        } finally {
            tableLock.readLock().unlock();
        }
    }
}
