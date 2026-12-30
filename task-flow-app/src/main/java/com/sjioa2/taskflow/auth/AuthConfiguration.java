package com.sjioa2.taskflow.auth;

import com.sjioa2.taskflow.core.auth.AuthService;
import com.sjioa2.taskflow.core.auth.AuthSessionStore;
import com.sjioa2.taskflow.core.user.PasswordVerifier;
import com.sjioa2.taskflow.core.user.UserRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;

@Configuration
public class AuthConfiguration {
    @Bean
    Clock authClock() {
        return Clock.systemUTC();
    }

    @Bean
    AuthService authService(
            UserRepository userRepository, PasswordVerifier passwordVerifier, AuthSessionStore sessionStore, Clock authClock) {
        return new AuthService(userRepository, passwordVerifier, sessionStore, authClock);
    }
}
