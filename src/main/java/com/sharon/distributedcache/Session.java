
package com.sharon.distributedcache;

public class Session {

    private final String sessionId;
    private final String userId;
    private final String username;
    private final long expiryTime;

    public Session(
            String sessionId,
            String userId,
            String username,
            long durationMillis) {

        this.sessionId = sessionId;
        this.userId = userId;
        this.username = username;

        this.expiryTime =
                System.currentTimeMillis() + durationMillis;
    }

    public String getSessionId() {
        return sessionId;
    }

    public String getUserId() {
        return userId;
    }

    public String getUsername() {
        return username;
    }

    public boolean isExpired() {
        return System.currentTimeMillis() >= expiryTime;
    }

    public long getExpiryTime() {
        return expiryTime;
    }
}
