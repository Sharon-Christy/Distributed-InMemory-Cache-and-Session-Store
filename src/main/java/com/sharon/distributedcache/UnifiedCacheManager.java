package com.sharon.distributedcache;

public class UnifiedCacheManager {

    private final CacheIndex index;
    private final PersistentCache cache;

    public UnifiedCacheManager(CacheIndex index) {
        this.index = index;
        this.cache = new PersistentCache();
    }

    // Store a key-value pair
    public void put(String key, String value) {

        System.out.println("\nSTORING: " + key);

        // Save in SQLite and memory
        cache.put(key, value);

        // Add key to selected hash set
        index.add(key);

        System.out.println("Key added to hash index.");
    }

    // Retrieve a value
    public String get(String key) {

        System.out.println("\nRETRIEVING: " + key);

        String value = cache.get(key);

        if (value != null) {
            index.add(key);
            return value;
        }

        index.remove(key);

        System.out.println("Key not found.");

        return null;
    }

    // Verify actual record existence
    public boolean contains(String key) {

        // Check RAM or SQLite first
        String value = cache.get(key);

        if (value != null) {

            // Synchronize the hash index
            index.add(key);

            return true;
        }

        // Remove stale index entry
        index.remove(key);

        return false;
    }

    // Remove a record
    public void remove(String key) {

        System.out.println("\nREMOVING: " + key);

        // Delete from SQLite and memory
        cache.remove(key);

        // Remove from hash index
        index.remove(key);

        System.out.println("Record removed successfully.");
    }

    // Display cache status
    public void displayStatus() {

        System.out.println("\nCACHE STATUS");

        System.out.println(
                "Memory records: " + cache.getMemorySize()
        );
    }
}