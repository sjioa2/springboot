package com.sjioa2.taskflow.core.auth;

import java.time.Duration;
import java.time.OffsetDateTime;
import java.util.Optional;

public interface AuthSessionStore {
    void save(AuthSession session);

    Optional<AuthSession> refreshIfActive(String token, OffsetDateTime now, Duration inactivityTimeout);

    void delete(String token);
}
