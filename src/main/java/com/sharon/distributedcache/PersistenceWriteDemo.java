package com.sharon.distributedcache;

public class PersistenceWriteDemo {

    public static void main(String[] args) {

        System.out.println("PERSISTENCE WRITE TEST");
        System.out.println("======================");

        UnifiedCacheManager manager =
                new UnifiedCacheManager(new ChainedSetIndex());

        // Store a record
        manager.put("restart_test_user", "Sharon");

        System.out.println("\nRecord saved successfully.");
        System.out.println("Now stop this application.");
    }
}