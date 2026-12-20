package com.sjioa2.taskflow.core.user;

public interface PasswordHasher {
    String hash(String rawPassword);
}
