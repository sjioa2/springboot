package com.sjioa2.taskflow.core.user;

import org.jspecify.annotations.NullMarked;

@NullMarked
public class PasswordMustDifferException extends RuntimeException {
    public PasswordMustDifferException() {
        super("New password must be different from the current password");
    }
}
