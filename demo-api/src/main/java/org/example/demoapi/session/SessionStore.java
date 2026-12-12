package org.example.demoapi.session;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

import org.example.demoapi.common.UnauthenticatedException;
import org.springframework.stereotype.Component;

@Component
class SessionStore {

    private final Map<String, Session> sessions = new ConcurrentHashMap<>();

    Session create(String username) {
        Session session = new Session(UUID.randomUUID().toString(), username, 0);
        sessions.put(session.id(), session);
        return session;
    }

    Session visit(String sessionId) {
        Session session = sessionId == null ? null : sessions.computeIfPresent(sessionId, (id, s) -> s.visited());
        if (session == null) {
            throw new UnauthenticatedException("No valid session cookie present");
        }
        return session;
    }

    void invalidate(String sessionId) {
        if (sessionId != null) {
            sessions.remove(sessionId);
        }
    }
}
