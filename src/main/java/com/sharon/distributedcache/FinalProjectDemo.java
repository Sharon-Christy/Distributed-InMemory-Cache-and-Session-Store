
package com.sharon.distributedcache;

public class FinalProjectDemo {

    public static void main(String[] args) {

        System.out.println("========================================");
        System.out.println(" DISTRIBUTED IN-MEMORY CACHE AND SESSION STORE");
        System.out.println("========================================");

        // PART 1: UNIFIED CACHE SYSTEM

        System.out.println("\nPART 1: CACHE MANAGEMENT");
        System.out.println("------------------------");

        // Select the resizable concurrent hash set
        UnifiedCacheManager cache =
                new UnifiedCacheManager(new ResizableSetIndex());

        // Store records
        cache.put("user101", "Sharon");
        cache.put("user102", "Priya");
        cache.put("user103", "Anu");

        // Retrieve records
        System.out.println("\nRETRIEVING RECORDS");

        System.out.println("User101: " + cache.get("user101"));
        System.out.println("User102: " + cache.get("user102"));

        // Check record
        System.out.println("\nCHECKING RECORD");

        System.out.println(
                "User103 exists: " + cache.contains("user103")
        );

        // Remove record
        System.out.println("\nREMOVING RECORD");

        cache.remove("user102");

        System.out.println(
                "User102 exists: " + cache.contains("user102")
        );

        cache.displayStatus();


        // PART 2: SESSION MANAGEMENT

        System.out.println("\n\nPART 2: SESSION MANAGEMENT");
        System.out.println("---------------------------");

        IntegratedSessionService sessionService =
                new IntegratedSessionService();

        // Create sessions
        System.out.println("\nCREATING USER SESSIONS");

        Session session1 =
                sessionService.createSession("101", "Sharon");

        Session session2 =
                sessionService.createSession("102", "Priya");

        System.out.println(
                "Sharon Session ID: " + session1.getSessionId()
        );

        System.out.println(
                "Priya Session ID: " + session2.getSessionId()
        );

        // Validate session
        System.out.println("\nVALIDATING SESSIONS");

        System.out.println(
                "Sharon valid: " +
                sessionService.validateSession(
                        session1.getSessionId()
                )
        );

        // Retrieve session
        System.out.println("\nRETRIEVING SESSION");

        sessionService.getSession(session1.getSessionId());

        // Logout
        System.out.println("\nLOGGING OUT SHARON");

        System.out.println(
                "Logout successful: " +
                sessionService.logout(session1.getSessionId())
        );

        // Validate after logout
        System.out.println("\nCHECKING SESSION AFTER LOGOUT");

        System.out.println(
                "Sharon valid: " +
                sessionService.validateSession(
                        session1.getSessionId()
                )
        );

        System.out.println(
                "Priya valid: " +
                sessionService.validateSession(
                        session2.getSessionId()
                )
        );

        // Count active sessions
        System.out.println("\nACTIVE SESSION COUNT");

        System.out.println(
                "Active sessions: " +
                sessionService.getActiveSessionCount()
        );

        // Display status
        sessionService.displayCacheStatus();
        sessionService.displayNodes();

        System.out.println("\n========================================");
        System.out.println(" FINAL PROJECT DEMONSTRATION COMPLETED");
        System.out.println("========================================");
    }
}
