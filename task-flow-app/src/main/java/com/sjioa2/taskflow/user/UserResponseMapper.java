package com.sjioa2.taskflow.user;

import com.sjioa2.taskflow.api.user.UserResponse;
import com.sjioa2.taskflow.core.user.User;

import java.util.stream.Collectors;

public final class UserResponseMapper {
    private UserResponseMapper() {
    }

    public static UserResponse toResponse(User user) {
        return new UserResponse(
                user.id(),
                user.email(),
                user.displayName(),
                user.status(),
                user.timeZone(),
                user.locale(),
                user.theme(),
                user.emailNotificationsEnabled(),
                user.pushNotificationsEnabled(),
                user.mustChangePassword(),
                user.roles().stream().map(Enum::name).collect(Collectors.toUnmodifiableSet()),
                user.onboardingCompletedAt(),
                user.createdAt(),
                user.updatedAt());
    }
}
