package com.sjioa2.taskflow.core.user;

public class EmailAlreadyExistsException extends RuntimeException {
    public EmailAlreadyExistsException(String email) {
        super("A user with email " + email + " already exists");
    }
}
