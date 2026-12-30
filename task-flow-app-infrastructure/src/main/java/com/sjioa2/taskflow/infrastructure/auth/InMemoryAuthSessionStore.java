package com.sjioa2.taskflow.infrastructure.auth;

import com.sjioa2.taskflow.core.auth.AuthSession;
import com.sjioa2.taskflow.core.auth.AuthService;
import com.sjioa2.taskflow.core.auth.AuthSessionStore;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Duration;
import java.time.OffsetDateTime;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

@Component
public class InMemoryAuthSessionStore implements AuthSessionStore {
    private final ConcurrentHashMap<String, AuthSession> sessions = new ConcurrentHashMap<>();

    @Override
    public void save(AuthSession session) {
        sessions.put(session.token(), session);
    }

    @Override
    public Optional<AuthSession> refreshIfActive(String token, OffsetDateTime now, Duration inactivityTimeout) {
        AuthSession refreshedSession = sessions.computeIfPresent(token, (_, session) -> {
            if (Duration.between(session.lastActivity(), now).compareTo(inactivityTimeout) > 0) {
                return null;
            }
            OffsetDateTime activityTime = now.isAfter(session.lastActivity()) ? now : session.lastActivity();
            return session.withLastActivity(activityTime);
        });
        return Optional.ofNullable(refreshedSession);
    }

    @Override
    public void delete(String token) {
        sessions.remove(token);
    }

    @Scheduled(fixedRate = 60_000)
    void removeExpiredSessions() {
        removeExpiredSessions(OffsetDateTime.now());
    }

    void removeExpiredSessions(OffsetDateTime now) {
        sessions.forEach((token, session) -> {
            if (Duration.between(session.lastActivity(), now).compareTo(AuthService.INACTIVITY_TIMEOUT) > 0) {
                sessions.remove(token, session);
            }
        });
    }
}
