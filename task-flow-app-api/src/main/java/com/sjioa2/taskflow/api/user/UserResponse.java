package com.sjioa2.taskflow.api.user;

import java.time.OffsetDateTime;
import java.util.UUID;

public record UserResponse(
        UUID id,
        String email,
        String displayName,
        int role,
        int status,
        String timeZone,
        String locale,
        String theme,
        boolean emailNotificationsEnabled,
        boolean pushNotificationsEnabled,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt) {
}
