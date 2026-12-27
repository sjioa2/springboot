package com.sjioa2.taskflow.core.user;

import java.util.Set;
import org.jspecify.annotations.Nullable;

public record CreateUserCommand(
        String email,
        String displayName,
        String password,
        int role,
        int status,
        @Nullable String timeZone,
        @Nullable String locale,
        @Nullable String theme,
        @Nullable Boolean emailNotificationsEnabled,
        @Nullable Boolean pushNotificationsEnabled,
        @Nullable Set<Role> roles) {
}
