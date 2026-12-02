package com.sharon.distributedcache;

import java.util.*;

public class LFUCache<K, V> {

    // Stores key and value with its frequency
    private static class Node<V> {
        V value;
        int frequency;

        Node(V value) {
            this.value = value;
            this.frequency = 1;
        }
    }

    private int capacity;

    // Stores key and its node
    private Map<K, Node<V>> cache = new HashMap<>();

    // Stores keys grouped by frequency
    private Map<Integer, LinkedHashSet<K>> frequencyMap =
            new HashMap<>();

    // Tracks the minimum frequency
    private int minFrequency = 0;

    public LFUCache(int capacity) {

        if (capacity <= 0) {
            throw new IllegalArgumentException(
                    "Capacity must be greater than zero"
            );
        }

        this.capacity = capacity;
    }

    // Increase the frequency when a key is accessed
    private void increaseFrequency(K key, Node<V> node) {

        int oldFrequency = node.frequency;

        LinkedHashSet<K> oldKeys =
                frequencyMap.get(oldFrequency);

        oldKeys.remove(key);

        // Remove empty frequency group
        if (oldKeys.isEmpty()) {

            frequencyMap.remove(oldFrequency);

            if (minFrequency == oldFrequency) {
                minFrequency++;
            }
        }

        // Increase frequency
        node.frequency++;

        // Add key to its new frequency group
        frequencyMap
                .computeIfAbsent(
                        node.frequency,
                        f -> new LinkedHashSet<>()
                )
                .add(key);
    }

    // Retrieve a value
    public V get(K key) {

        Node<V> node = cache.get(key);

        if (node == null) {
            return null;
        }

        increaseFrequency(key, node);

        return node.value;
    }

    // Insert or update a value
    public void put(K key, V value) {

        if (cache.containsKey(key)) {

            Node<V> node = cache.get(key);

            node.value = value;

            increaseFrequency(key, node);

            return;
        }

        // Remove LFU entry if cache is full
        if (cache.size() >= capacity) {

            LinkedHashSet<K> leastUsedKeys =
                    frequencyMap.get(minFrequency);

            // Remove the oldest key among equal frequencies
            K keyToRemove =
                    leastUsedKeys.iterator().next();

            leastUsedKeys.remove(keyToRemove);

            if (leastUsedKeys.isEmpty()) {
                frequencyMap.remove(minFrequency);
            }

            cache.remove(keyToRemove);

            System.out.println(
                    "Evicted: " + keyToRemove
            );
        }

        // Insert new entry with frequency 1
        Node<V> newNode = new Node<>(value);

        cache.put(key, newNode);

        frequencyMap
                .computeIfAbsent(
                        1,
                        f -> new LinkedHashSet<>()
                )
                .add(key);

        minFrequency = 1;
    }

    // Display all cache entries
    public void displayCache() {

        System.out.println("Cache entries:");

        for (Map.Entry<K, Node<V>> entry :
                cache.entrySet()) {

            System.out.println(
                    entry.getKey()
                    + " : " + entry.getValue().value
                    + " | Frequency: "
                    + entry.getValue().frequency
            );
        }
    }

    public int size() {
        return cache.size();
    }
}