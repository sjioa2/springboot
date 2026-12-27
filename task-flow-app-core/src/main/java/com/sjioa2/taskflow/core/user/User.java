package com.sjioa2.taskflow.core.user;

import java.time.OffsetDateTime;
import java.util.Set;
import java.util.UUID;
import org.jspecify.annotations.Nullable;

public record User(
        UUID id,
        String email,
        String displayName,
        String passwordHash,
        int role,
        int status,
        String timeZone,
        String locale,
        String theme,
        boolean emailNotificationsEnabled,
        boolean pushNotificationsEnabled,
        Set<Role> roles,
        @Nullable OffsetDateTime onboardingCompletedAt,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt) {
}
