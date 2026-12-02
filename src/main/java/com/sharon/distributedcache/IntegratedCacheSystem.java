
package com.sharon.distributedcache;

public class IntegratedCacheSystem {

    private PersistentCache persistentCache;

    private ReplicatedCacheManager replicatedCache;

    // Constructor
    public IntegratedCacheSystem() {

        persistentCache = new PersistentCache();

        replicatedCache = new ReplicatedCacheManager();
    }

    // Store data in SQLite-backed cache and replica nodes
    public void put(String key, String value) {

        System.out.println("\nSTORING: " + key);

        // Store in memory and SQLite
        persistentCache.put(key, value);

        // Store copies across distributed nodes
        replicatedCache.put(key, value);

        System.out.println("Integrated storage completed.");
    }

    // Retrieve data
    public String get(String key) {

        System.out.println("\nRETRIEVING: " + key);

        // First check persistent cache
        String value = persistentCache.get(key);

        if (value != null) {

            System.out.println("Retrieved from persistent cache.");

            return value;
        }

        // If not found, try replica nodes
        value = replicatedCache.get(key);

        if (value != null) {

            System.out.println("Retrieved from replica.");

            // Restore the recovered value into persistent storage
            persistentCache.put(key, value);

            return value;
        }

        System.out.println("Key not found.");

        return null;
    }

    // Display node information
    public void displayNodes() {

        System.out.println("\nDISTRIBUTED NODE STATUS");

        replicatedCache.displayNodes();
    }

    // Display persistent cache information
    public void displayCacheStatus() {

        System.out.println("\nPERSISTENT CACHE STATUS");

        System.out.println(
                "Memory records: " +
                persistentCache.getMemorySize()
        );
    }
}
