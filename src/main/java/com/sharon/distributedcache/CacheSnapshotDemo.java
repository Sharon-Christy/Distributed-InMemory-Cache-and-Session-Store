
package com.sharon.distributedcache;

public class CacheSnapshotDemo {

    public static void main(String[] args) {

        PersistentCache cache = new PersistentCache();

        CacheSnapshotManager snapshot =
                new CacheSnapshotManager();

        System.out.println("CACHE SNAPSHOT AND RECOVERY");
        System.out.println("---------------------------");

        // Step 1: Prepare snapshot tables
        System.out.println("\n1. PREPARE SNAPSHOT");

        snapshot.createSnapshotTables();

        // Step 2: Store cache records
        System.out.println("\n2. STORE CACHE DATA");

        cache.put("snap101", "Sharon");
        cache.put("snap102", "Priya");
        cache.put("snap103", "Anu");

        // Step 3: Create snapshot
        System.out.println("\n3. CREATE SNAPSHOT");

        snapshot.createSnapshot();

        // Step 4: Modify current data
        System.out.println("\n4. MODIFY CACHE DATA");

        cache.put("snap101", "Modified Sharon");
        cache.remove("snap102");

        // Step 5: Recover snapshot
        System.out.println("\n5. RECOVER SNAPSHOT");

        snapshot.restoreLatestSnapshot();

        // Step 6: Verify recovered data
        System.out.println("\n6. VERIFY RECOVERED DATA");

        PersistentCache recoveredCache =
                new PersistentCache();

        System.out.println("snap101: " +
                recoveredCache.get("snap101"));

        System.out.println("snap102: " +
                recoveredCache.get("snap102"));

        System.out.println("snap103: " +
                recoveredCache.get("snap103"));
    }
}
