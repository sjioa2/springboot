package com.sjioa2.taskflow.infrastructure.auth;

import com.sjioa2.taskflow.core.auth.AuthSession;
import com.sjioa2.taskflow.core.auth.AuthSessionStore;
import java.time.Duration;
import java.time.OffsetDateTime;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicReference;
import org.springframework.stereotype.Component;

@Component
public class InMemoryAuthSessionStore implements AuthSessionStore {
    private final ConcurrentHashMap<String, AuthSession> sessions = new ConcurrentHashMap<>();

    @Override
    public void save(AuthSession session) {
        sessions.put(session.token(), session);
    }

    @Override
    public Optional<AuthSession> refreshIfActive(String token, OffsetDateTime now, Duration inactivityTimeout) {
        AtomicReference<AuthSession> refreshedSession = new AtomicReference<>();
        sessions.computeIfPresent(token, (key, session) -> {
            if (Duration.between(session.lastActivity(), now).compareTo(inactivityTimeout) > 0) {
                return null;
            }
            OffsetDateTime activityTime = now.isAfter(session.lastActivity()) ? now : session.lastActivity();
            AuthSession refreshed = session.withLastActivity(activityTime);
            refreshedSession.set(refreshed);
            return refreshed;
        });
        return Optional.ofNullable(refreshedSession.get());
    }

    @Override
    public void delete(String token) {
        sessions.remove(token);
    }
}
