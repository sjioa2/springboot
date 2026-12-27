package com.sjioa2.taskflow.core.user;

import java.util.Set;
import org.jspecify.annotations.Nullable;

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
