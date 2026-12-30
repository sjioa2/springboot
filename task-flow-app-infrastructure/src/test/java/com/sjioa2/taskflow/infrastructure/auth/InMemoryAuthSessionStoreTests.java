package com.sjioa2.taskflow.infrastructure.auth;

import com.sjioa2.taskflow.core.auth.AuthSession;
import org.junit.jupiter.api.Test;

import java.time.Duration;
import java.time.OffsetDateTime;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

class InMemoryAuthSessionStoreTests {
    private static final Duration TIMEOUT = Duration.ofMinutes(5);
    private static final OffsetDateTime START = OffsetDateTime.parse("2026-01-01T00:00:00Z");

    private final InMemoryAuthSessionStore store = new InMemoryAuthSessionStore();

    @Test
    void refreshesActivityOnValidRequestAndKeepsSlidingWindowAlive() {
        AuthSession session = session("valid-token");
        store.save(session);

        AuthSession refreshed = store.refreshIfActive(session.token(), START.plusMinutes(4), TIMEOUT).orElseThrow();
        assertEquals(START.plusMinutes(4), refreshed.lastActivity());
        assertTrue(store.refreshIfActive(session.token(), START.plusMinutes(9), TIMEOUT).isPresent());
    }

    @Test
    void expiresAndRemovesSessionAfterMoreThanFiveMinutesOfInactivity() {
        AuthSession session = session("expired-token");
        store.save(session);

        assertTrue(store.refreshIfActive(session.token(), START.plus(TIMEOUT), TIMEOUT).isPresent());
        assertFalse(store.refreshIfActive(session.token(), START.plusMinutes(10).plusNanos(1), TIMEOUT).isPresent());
        assertFalse(store.refreshIfActive(session.token(), START.plusMinutes(10).plusSeconds(1), TIMEOUT).isPresent());
    }

    @Test
    void removesExpiredSessionsWithoutRemovingActiveSessions() {
        AuthSession expiredSession = session("expired-token");
        AuthSession activeSession = session("active-token").withLastActivity(START.plusMinutes(1));
        store.save(expiredSession);
        store.save(activeSession);

        OffsetDateTime cleanupTime = START.plus(TIMEOUT).plusNanos(1);
        store.removeExpiredSessions(cleanupTime);

        assertFalse(store.refreshIfActive(expiredSession.token(), START.plusMinutes(1), TIMEOUT).isPresent());
        assertTrue(store.refreshIfActive(activeSession.token(), cleanupTime, TIMEOUT).isPresent());
    }

    @Test
    void deletesSessionOnLogout() {
        AuthSession session = session("logout-token");
        store.save(session);
        store.delete(session.token());

        assertFalse(store.refreshIfActive(session.token(), START.plusSeconds(1), TIMEOUT).isPresent());
    }

    private static AuthSession session(String token) {
        return new AuthSession(token, UUID.randomUUID(), "person@example.com", START);
    }
}
