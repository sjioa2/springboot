package com.sjioa2.taskflow.core.user;

import org.jspecify.annotations.Nullable;

public interface PasswordVerifier {
    boolean matches(String rawPassword, @Nullable String encodedPassword);
}
