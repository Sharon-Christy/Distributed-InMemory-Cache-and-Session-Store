package com.sharon.distributedcache;

public class CompleteIntegrationDemo {

    public static void main(String[] args) {

        IntegratedSessionService service =
                new IntegratedSessionService();

        System.out.println("COMPLETE DISTRIBUTED CACHE SYSTEM");
        System.out.println("==================================");

        // Step 1: Create user sessions
        System.out.println("\n1. CREATE USER SESSIONS");

        Session s1 =
                service.createSession("USER101", "Sharon");

        Session s2 =
                service.createSession("USER102", "Priya");

        Session s3 =
                service.createSession("USER103", "Anu");

        System.out.println("Three user sessions created.");

        // Step 2: Validate sessions
        System.out.println("\n2. VALIDATE SESSIONS");

        System.out.println(
                "Sharon: " + service.validateSession(s1.getSessionId())
        );

        System.out.println(
                "Priya: " + service.validateSession(s2.getSessionId())
        );

        System.out.println(
                "Anu: " + service.validateSession(s3.getSessionId())
        );

        // Step 3: Retrieve sessions
        System.out.println("\n3. RETRIEVE USER SESSIONS");

        Session result =
                service.getSession(s1.getSessionId());

        if (result != null) {
            System.out.println("Retrieved: " + result.getUsername());
        }

        // Step 4: Logout one user
        System.out.println("\n4. LOGOUT SHARON");

        System.out.println(
                "Logout successful: " +
                service.logout(s1.getSessionId())
        );

        // Step 5: Check remaining sessions
        System.out.println("\n5. CHECK REMAINING SESSIONS");

        System.out.println(
                "Sharon: " + service.validateSession(s1.getSessionId())
        );

        System.out.println(
                "Priya: " + service.validateSession(s2.getSessionId())
        );

        System.out.println(
                "Anu: " + service.validateSession(s3.getSessionId())
        );

        System.out.println(
                "Active sessions: " +
                service.getActiveSessionCount()
        );

        // Step 6: Display cache
        System.out.println("\n6. CACHE STATUS");

        service.displayCacheStatus();

        // Step 7: Display distributed nodes
        System.out.println("\n7. DISTRIBUTED NODE STATUS");

        service.displayNodes();

        System.out.println("\nALL INTEGRATION TESTS COMPLETED");
    }
}