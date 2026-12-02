package com.sharon.distributedcache;

import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class SessionManager {

    private final ConcurrentHashMap<String, Session> sessions =
            new ConcurrentHashMap<>();

    private final long sessionDuration;

    // Default constructor: 30 minutes
    public SessionManager() {
        this.sessionDuration = 30 * 60 * 1000L;
    }

    // Custom constructor: allows us to set TTL
    public SessionManager(long durationMillis) {

        if (durationMillis <= 0) {
            throw new IllegalArgumentException(
                    "Session duration must be positive"
            );
        }

        this.sessionDuration = durationMillis;
    }

    // Create a new user session
    public Session createSession(String userId, String username) {

        String sessionId = UUID.randomUUID().toString();

        Session session = new Session(
                sessionId,
                userId,
                username,
                sessionDuration
        );

        sessions.put(sessionId, session);

        return session;
    }

    // Validate a session
    public boolean validateSession(String sessionId) {

        Session session = sessions.get(sessionId);

        if (session == null) {
            return false;
        }

        if (session.isExpired()) {

            sessions.remove(sessionId, session);

            return false;
        }

        return true;
    }

    // Retrieve session information
    public Session getSession(String sessionId) {

        if (!validateSession(sessionId)) {
            return null;
        }

        return sessions.get(sessionId);
    }

    // Logout user
    public boolean logout(String sessionId) {

        return sessions.remove(sessionId) != null;
    }

    // Total active session count
    public int getActiveSessionCount() {

        return sessions.size();
    }
}