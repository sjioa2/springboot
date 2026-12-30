package com.sjioa2.taskflow.api.user;

import org.jspecify.annotations.Nullable;

import java.time.OffsetDateTime;
import java.util.Set;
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
        Set<String> roles,
        @Nullable OffsetDateTime onboardingCompletedAt,
        OffsetDateTime createdAt,
        OffsetDateTime updatedAt) {
}
