package com.sjioa2.taskflow.infrastructure.user;

import com.sjioa2.taskflow.core.user.PasswordHasher;
import com.sjioa2.taskflow.core.user.PasswordVerifier;
import org.jspecify.annotations.Nullable;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.security.crypto.password.Pbkdf2PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.UUID;

@Component
public class Pbkdf2PasswordHasher implements PasswordHasher, PasswordVerifier {
    private final PasswordEncoder passwordEncoder = Pbkdf2PasswordEncoder.defaultsForSpringSecurity_v5_8();
    private final String dummyPasswordHash = passwordEncoder.encode(UUID.randomUUID().toString());

    @Override
    public String hash(String rawPassword) {
        return passwordEncoder.encode(rawPassword);
    }

    @Override
    public boolean matches(String rawPassword, @Nullable String encodedPassword) {
        String passwordHash = encodedPassword == null ? dummyPasswordHash : encodedPassword;
        boolean matches = passwordEncoder.matches(rawPassword, passwordHash);
        return encodedPassword != null && matches;
    }
}
