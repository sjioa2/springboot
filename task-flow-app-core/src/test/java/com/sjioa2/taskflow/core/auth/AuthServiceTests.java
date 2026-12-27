package com.sjioa2.taskflow.core.auth;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.sjioa2.taskflow.core.user.PasswordVerifier;
import com.sjioa2.taskflow.core.user.User;
import com.sjioa2.taskflow.core.user.UserRepository;
import com.sjioa2.taskflow.core.user.Role;
import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import org.junit.jupiter.api.Test;

class AuthServiceTests {
    private static final Clock CLOCK = Clock.fixed(Instant.parse("2026-01-01T00:00:00Z"), ZoneOffset.UTC);

    private final UserRepository userRepository = mock(UserRepository.class);
    private final PasswordVerifier passwordVerifier = mock(PasswordVerifier.class);
    private final AuthSessionStore sessionStore = mock(AuthSessionStore.class);
    private final AuthService authService = new AuthService(userRepository, passwordVerifier, sessionStore, CLOCK);

    @Test
    void logsInUsingNormalizedEmailAndCreatesFiveMinuteSession() {
        User user = user("person@example.com", "encoded-password");
        when(userRepository.findByEmail("person@example.com")).thenReturn(Optional.of(user));
        when(passwordVerifier.matches("password", "encoded-password")).thenReturn(true);

        AuthSession session = authService.login(" Person@Example.com ", "password");

        assertEquals(user.id(), session.userId());
        assertEquals(user.email(), session.email());
        assertEquals(Instant.parse("2026-01-01T00:00:00Z"), session.lastActivity().toInstant());
        verify(sessionStore).save(session);
        assertEquals(java.time.Duration.ofMinutes(5), AuthService.INACTIVITY_TIMEOUT);
    }

    @Test
    void rejectsUnknownUserAfterPerformingDummyPasswordVerification() {
        when(userRepository.findByEmail("unknown@example.com")).thenReturn(Optional.empty());

        assertThrows(InvalidCredentialsException.class, () -> authService.login("unknown@example.com", "password"));
        verify(passwordVerifier).matches("password", null);
    }

    @Test
    void rejectsIncorrectPassword() {
        User user = user("person@example.com", "encoded-password");
        when(userRepository.findByEmail("person@example.com")).thenReturn(Optional.of(user));
        when(passwordVerifier.matches("incorrect", "encoded-password")).thenReturn(false);

        assertThrows(InvalidCredentialsException.class, () -> authService.login("person@example.com", "incorrect"));
    }

    private static User user(String email, String passwordHash) {
        return new User(
                UUID.randomUUID(),
                email,
                "Test User",
                passwordHash,
                1,
                1,
                "UTC",
                "en-US",
                "system",
                true,
                true,
                Set.of(Role.END_USER),
                null,
                java.time.OffsetDateTime.parse("2026-01-01T00:00:00Z"),
                java.time.OffsetDateTime.parse("2026-01-01T00:00:00Z"));
    }
}
