package com.sjioa2.taskflow.core.user;

public enum Role {
    SUPER_ADMIN,
    ADMIN,
    DEVELOPER,
    END_USER;

    public static Role fromLegacyCode(int code) {
        return switch (code) {
            case 1 -> SUPER_ADMIN;
            case 2 -> ADMIN;
            case 3 -> DEVELOPER;
            case 4 -> END_USER;
            default -> END_USER;
        };
    }
}
