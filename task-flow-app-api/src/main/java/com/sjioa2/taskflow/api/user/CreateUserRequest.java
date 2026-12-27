package com.sjioa2.taskflow.api.user;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.util.Set;
import org.jspecify.annotations.Nullable;

public record CreateUserRequest(
        @NotBlank @Email @Size(max = 320) String email,
        @NotBlank @Size(min = 12, max = 128) String password,
        @NotBlank @Size(max = 100) String displayName,
        @NotNull Integer role,
        @NotNull Integer status,
        @Nullable @Size(max = 100) String timeZone,
        @Nullable @Size(max = 35) String locale,
        @Nullable @Size(max = 35) String theme,
        @Nullable Boolean emailNotificationsEnabled,
        @Nullable Boolean pushNotificationsEnabled,
        @Nullable Set<@Pattern(regexp = "SUPER_ADMIN|ADMIN|DEVELOPER|END_USER") String> roles) {
}
