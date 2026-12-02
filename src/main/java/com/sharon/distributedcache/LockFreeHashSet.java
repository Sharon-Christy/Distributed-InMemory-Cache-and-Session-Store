
package com.sharon.distributedcache;

import java.util.ArrayList;
import java.util.concurrent.atomic.AtomicReferenceArray;

public class LockFreeHashSet {

    // Initial number of buckets
    private final int capacity = 16;

    // Atomic array to store bucket references
    private final AtomicReferenceArray<Node> buckets;

    // Immutable linked-list node
    private static class Node {

        final String value;
        final Node next;

        Node(String value, Node next) {
            this.value = value;
            this.next = next;
        }
    }

    // Constructor
    public LockFreeHashSet() {

        buckets = new AtomicReferenceArray<>(capacity);
    }

    // Calculate bucket index
    private int getIndex(String key) {

        return Math.floorMod(key.hashCode(), capacity);
    }

    // Search an element
    public boolean contains(String key) {

        int index = getIndex(key);

        Node current = buckets.get(index);

        while (current != null) {

            if (current.value.equals(key)) {
                return true;
            }

            current = current.next;
        }

        return false;
    }

    // Insert an element using CAS
    public boolean add(String key) {

        int index = getIndex(key);

        while (true) {

            // Read current bucket
            Node oldHead = buckets.get(index);

            Node current = oldHead;

            // Check whether element already exists
            while (current != null) {

                if (current.value.equals(key)) {
                    return false;
                }

                current = current.next;
            }

            // Create a new node
            Node newHead = new Node(key, oldHead);

            // Compare-And-Swap operation
            if (buckets.compareAndSet(
                    index, oldHead, newHead)) {

                return true;
            }

            // If CAS fails, retry
        }
    }

    // Remove an element using CAS
    public boolean remove(String key) {

        int index = getIndex(key);

        while (true) {

            // Read current bucket
            Node oldHead = buckets.get(index);

            // Check whether element exists
            if (!containsInChain(oldHead, key)) {
                return false;
            }

            // Create a new chain without the element
            Node newHead = rebuildWithout(oldHead, key);

            // Atomically replace the old bucket
            if (buckets.compareAndSet(
                    index, oldHead, newHead)) {

                return true;
            }

            // If CAS fails, retry
        }
    }

    // Check element inside a linked chain
    private boolean containsInChain(Node head, String key) {

        Node current = head;

        while (current != null) {

            if (current.value.equals(key)) {
                return true;
            }

            current = current.next;
        }

        return false;
    }

    // Rebuild the chain without the deleted element
    private Node rebuildWithout(Node oldHead, String key) {

        ArrayList<String> values = new ArrayList<>();

        Node current = oldHead;

        while (current != null) {

            if (!current.value.equals(key)) {
                values.add(current.value);
            }

            current = current.next;
        }

        Node newHead = null;

        // Rebuild the linked list
        for (int i = values.size() - 1; i >= 0; i--) {

            newHead = new Node(values.get(i), newHead);
        }

        return newHead;
    }
}
