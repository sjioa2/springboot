package com.sjioa2.taskflow.api.auth;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record UpdateCurrentUserRequest(
        @NotBlank @Size(max = 100) String displayName,
        @NotBlank @Size(max = 100) String timeZone,
        @NotBlank @Size(max = 35) String locale,
        @NotBlank @Size(max = 35) String theme,
        @NotNull Boolean emailNotificationsEnabled,
        @NotNull Boolean pushNotificationsEnabled) {
}
