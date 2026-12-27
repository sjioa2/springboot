package com.sjioa2.taskflow.api.user;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.util.Set;
import org.jspecify.annotations.Nullable;

public record UpdateUserRequest(
        @NotBlank @Email @Size(max = 320) String email,
        @NotBlank @Size(max = 100) String displayName,
        @NotNull Integer role,
        @NotNull Integer status,
        @NotBlank @Size(max = 100) String timeZone,
        @NotBlank @Size(max = 35) String locale,
        @NotBlank @Size(max = 35) String theme,
        @NotNull Boolean emailNotificationsEnabled,
        @NotNull Boolean pushNotificationsEnabled,
        @NotNull @Size(min = 1) Set<@Pattern(regexp = "SUPER_ADMIN|ADMIN|DEVELOPER|END_USER") String> roles,
        @Nullable @Size(min = 12, max = 128) String password) {
}
