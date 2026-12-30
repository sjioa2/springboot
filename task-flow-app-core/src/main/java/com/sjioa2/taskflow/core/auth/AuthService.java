package com.sjioa2.taskflow.core.auth;

import com.sjioa2.taskflow.core.user.PasswordVerifier;
import com.sjioa2.taskflow.core.user.User;
import com.sjioa2.taskflow.core.user.UserRepository;

import java.time.Clock;
import java.time.Duration;
import java.time.OffsetDateTime;
import java.util.Locale;
import java.util.Optional;
import java.util.UUID;

public class AuthService {
    public static final Duration INACTIVITY_TIMEOUT = Duration.ofMinutes(5);

    private final UserRepository userRepository;
    private final PasswordVerifier passwordVerifier;
    private final AuthSessionStore sessionStore;
    private final Clock clock;

    public AuthService(
            UserRepository userRepository, PasswordVerifier passwordVerifier, AuthSessionStore sessionStore, Clock clock) {
        this.userRepository = userRepository;
        this.passwordVerifier = passwordVerifier;
        this.sessionStore = sessionStore;
        this.clock = clock;
    }

    public AuthSession login(String username, String password) {
        String email = username.trim().toLowerCase(Locale.ROOT);
        Optional<User> user = userRepository.findByEmail(email);
        boolean passwordMatches = passwordVerifier.matches(password, user.map(User::passwordHash).orElse(null));
        if (user.isEmpty() || !passwordMatches) {
            throw new InvalidCredentialsException();
        }
        User authenticatedUser = user.orElseThrow();

        AuthSession session =
                new AuthSession(
                        UUID.randomUUID().toString(),
                        authenticatedUser.id(),
                        authenticatedUser.email(),
                        OffsetDateTime.now(clock));
        sessionStore.save(session);
        return session;
    }

    public Optional<AuthSession> authenticate(String token) {
        return sessionStore.refreshIfActive(token, OffsetDateTime.now(clock), INACTIVITY_TIMEOUT);
    }

    public void logout(String token) {
        sessionStore.delete(token);
    }
}
