package com.sjioa2.taskflow.core.user;

import org.jspecify.annotations.Nullable;

import java.util.Set;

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
