package com.sjioa2.taskflow.core.user;

import org.jspecify.annotations.Nullable;

import java.util.Set;

public record UpdateUserCommand(
        String email,
        String displayName,
        int role,
        int status,
        String timeZone,
        String locale,
        String theme,
        boolean emailNotificationsEnabled,
        boolean pushNotificationsEnabled,
        Set<Role> roles,
        @Nullable String password) {
}
