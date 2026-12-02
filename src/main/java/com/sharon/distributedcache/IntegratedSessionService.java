package com.sharon.distributedcache;

public class IntegratedSessionService {

    private final SessionManager sessionManager;
    private final IntegratedCacheSystem cacheSystem;

    public IntegratedSessionService() {

        sessionManager = new SessionManager();
        cacheSystem = new IntegratedCacheSystem();
    }

    // Create session and store details
    public Session createSession(String userId, String username) {

        Session session =
                sessionManager.createSession(userId, username);

        String key = "session:" + session.getSessionId();

        String value =
                session.getUserId() + "|" + session.getUsername();

        cacheSystem.put(key, value);

        return session;
    }

    // Validate session
    public boolean validateSession(String sessionId) {

        return sessionManager.validateSession(sessionId);
    }

    // Retrieve session
    public Session getSession(String sessionId) {

        Session session =
                sessionManager.getSession(sessionId);

        if (session != null) {

            String key = "session:" + sessionId;

            System.out.println(
                    "Cache record: " + cacheSystem.get(key)
            );
        }

        return session;
    }

    // Logout user
    public boolean logout(String sessionId) {

        boolean result =
                sessionManager.logout(sessionId);

        if (result) {

            String key = "session:" + sessionId;

            cacheSystem.put(key, "LOGGED_OUT");
        }

        return result;
    }

    // Count active sessions
    public int getActiveSessionCount() {

        return sessionManager.getActiveSessionCount();
    }

    // Display distributed nodes
    public void displayNodes() {

        cacheSystem.displayNodes();
    }

    // Display cache status
    public void displayCacheStatus() {

        cacheSystem.displayCacheStatus();
    }
}