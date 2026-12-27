package com.sjioa2.taskflow.core.user;

public record UpdateUserProfileCommand(
        String displayName,
        String timeZone,
        String locale,
        String theme,
        boolean emailNotificationsEnabled,
        boolean pushNotificationsEnabled) {
}
