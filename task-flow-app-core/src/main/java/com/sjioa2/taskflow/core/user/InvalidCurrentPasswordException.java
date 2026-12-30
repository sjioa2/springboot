package com.sjioa2.taskflow.core.user;

import org.jspecify.annotations.NullMarked;

@NullMarked
public class InvalidCurrentPasswordException extends RuntimeException {
    public InvalidCurrentPasswordException() {
        super("Current password is incorrect");
    }
}
