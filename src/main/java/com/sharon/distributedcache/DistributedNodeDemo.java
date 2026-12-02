
package com.sharon.distributedcache;

public class DistributedNodeDemo {

    public static void main(String[] args) {

        System.out.println("DISTRIBUTED CACHE NODE DEMO");
        System.out.println("---------------------------");

        // Create one cache node
        DistributedCacheNode node1 =
                new DistributedCacheNode("Node-1");

        // Store data
        System.out.println("\n1. INSERT DATA");

        node1.put("user101", "Sharon");
        node1.put("user102", "Priya");

        // Retrieve data
        System.out.println("\n2. RETRIEVE DATA");

        System.out.println(
                "user101: " + node1.get("user101"));

        // Display size
        System.out.println("\n3. NODE INFORMATION");

        System.out.println(
                "Node name: " + node1.getNodeId());

        System.out.println(
                "Records: " + node1.size());

        System.out.println(
                "Active: " + node1.isActive());

        // Simulate node failure
        System.out.println("\n4. NODE FAILURE");

        node1.stopNode();

        System.out.println(
                "Active: " + node1.isActive());

        // Restart node
        System.out.println("\n5. NODE RESTART");

        node1.startNode();

        System.out.println(
                "Active: " + node1.isActive());

        System.out.println(
                "Recovered user101: " + node1.get("user101"));
    }
}
