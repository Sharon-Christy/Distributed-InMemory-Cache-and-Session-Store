
package com.sharon.distributedcache;

public class SessionDemo {

    public static void main(String[] args) {

        SessionManager manager = new SessionManager();

        System.out.println("SESSION MANAGEMENT DEMO");
        System.out.println("-----------------------");

        // Create sessions
        Session session1 =
                manager.createSession("USER101", "Sharon");

        Session session2 =
                manager.createSession("USER102", "Priya");

        System.out.println("\n1. SESSION CREATION");

        System.out.println(
                "Sharon Session ID: " +
                session1.getSessionId()
        );

        System.out.println(
                "Priya Session ID: " +
                session2.getSessionId()
        );

        // Validate session
        System.out.println("\n2. SESSION VALIDATION");

        System.out.println(
                "Sharon session valid: " +
                manager.validateSession(session1.getSessionId())
        );

        // Retrieve session
        System.out.println("\n3. SESSION RETRIEVAL");

        Session result =
                manager.getSession(session1.getSessionId());

        System.out.println(
                "Retrieved user: " + result.getUsername()
        );

        // Logout
        System.out.println("\n4. USER LOGOUT");

        System.out.println(
                "Logout successful: " +
                manager.logout(session1.getSessionId())
        );

        // Validate after logout
        System.out.println("\n5. VALIDATION AFTER LOGOUT");

        System.out.println(
                "Sharon session valid: " +
                manager.validateSession(session1.getSessionId())
        );

        System.out.println(
                "Remaining sessions: " +
                manager.getActiveSessionCount()
        );

        System.out.println("\nSession test completed!");
    }
}
