
package com.sharon.distributedcache;

public class CachePersistenceDemo {

    public static void main(String[] args) {

        CachePersistence database = new CachePersistence();

        System.out.println("CACHE DATABASE DEMO");
        System.out.println("-------------------");

        // Save records
        database.save("user101", "Sharon");
        database.save("user102", "Priya");
        database.save("user103", "Anu");

        // Retrieve records
        System.out.println("\nRETRIEVING DATA");

        System.out.println("user101: " + database.get("user101"));
        System.out.println("user102: " + database.get("user102"));
        System.out.println("user103: " + database.get("user103"));
    }
}
