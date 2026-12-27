package com.sjioa2.taskflow.core.auth;

import java.time.OffsetDateTime;
import java.util.UUID;

public record AuthSession(String token, UUID userId, String email, OffsetDateTime lastActivity) {
    public AuthSession withLastActivity(OffsetDateTime activityTime) {
        return new AuthSession(token, userId, email, activityTime);
    }
}
