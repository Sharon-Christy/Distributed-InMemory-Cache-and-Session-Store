package com.sharon.distributedcache;

public class IntegratedSessionDemo {

    public static void main(String[] args) {

        IntegratedSessionService service =
                new IntegratedSessionService();

        System.out.println("INTEGRATED SESSION MANAGEMENT");
        System.out.println("==============================");

        // 1. Create sessions
        System.out.println("\n1. CREATE USER SESSIONS");

        Session session1 =
                service.createSession("USER101", "Sharon");

        Session session2 =
                service.createSession("USER102", "Priya");

        System.out.println(
                "Sharon Session ID: " +
                session1.getSessionId()
        );

        System.out.println(
                "Priya Session ID: " +
                session2.getSessionId()
        );

        // 2. Validate sessions
        System.out.println("\n2. VALIDATE SESSIONS");

        System.out.println(
                "Sharon valid: " +
                service.validateSession(session1.getSessionId())
        );

        System.out.println(
                "Priya valid: " +
                service.validateSession(session2.getSessionId())
        );

        // 3. Retrieve session
        System.out.println("\n3. RETRIEVE SESSION");

        Session result =
                service.getSession(session1.getSessionId());

        if (result != null) {

            System.out.println(
                    "User ID: " + result.getUserId()
            );

            System.out.println(
                    "Username: " + result.getUsername()
            );
        }

        // 4. Logout
        System.out.println("\n4. LOGOUT");

        System.out.println(
                "Logout successful: " +
                service.logout(session1.getSessionId())
        );

        // 5. Validate after logout
        System.out.println("\n5. CHECK AFTER LOGOUT");

        System.out.println(
                "Sharon valid: " +
                service.validateSession(session1.getSessionId())
        );

        System.out.println(
                "Priya valid: " +
                service.validateSession(session2.getSessionId())
        );

        // 6. Active sessions
        System.out.println("\n6. ACTIVE SESSION COUNT");

        System.out.println(
                "Active sessions: " +
                service.getActiveSessionCount()
        );

        System.out.println("\nINTEGRATED SESSION TEST COMPLETED");
    }
}