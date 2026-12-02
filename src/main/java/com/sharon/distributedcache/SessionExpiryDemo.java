package com.sharon.distributedcache;

public class SessionExpiryDemo {

    public static void main(String[] args)
            throws InterruptedException {

        // Set session TTL to 3 seconds
        SessionManager manager = new SessionManager(3000);

        System.out.println("SESSION EXPIRATION TEST");
        System.out.println("-----------------------");

        // Create session
        Session session =
                manager.createSession("USER101", "Sharon");

        String sessionId = session.getSessionId();

        System.out.println("\n1. SESSION CREATED");

        System.out.println("Username: " + session.getUsername());

        System.out.println(
                "Session valid: " +
                manager.validateSession(sessionId)
        );

        System.out.println(
                "Active sessions: " +
                manager.getActiveSessionCount()
        );

        // Wait for 4 seconds
        System.out.println("\n2. WAITING FOR SESSION EXPIRATION");

        Thread.sleep(4000);

        System.out.println("4 seconds completed.");

        // Check expired session
        System.out.println("\n3. CHECK EXPIRED SESSION");

        System.out.println(
                "Session valid: " +
                manager.validateSession(sessionId)
        );

        System.out.println(
                "Active sessions: " +
                manager.getActiveSessionCount()
        );

        System.out.println("\nSESSION EXPIRATION TEST COMPLETED");
    }
}