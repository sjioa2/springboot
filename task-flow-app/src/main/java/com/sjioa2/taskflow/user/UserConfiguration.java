package com.sjioa2.taskflow.user;

import com.sjioa2.taskflow.core.user.PasswordHasher;
import com.sjioa2.taskflow.core.user.PasswordVerifier;
import com.sjioa2.taskflow.core.user.UserRepository;
import com.sjioa2.taskflow.core.user.UserService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.time.Clock;

@Configuration
public class UserConfiguration {
    @Bean
    UserService userService(
            UserRepository userRepository,
            PasswordHasher passwordHasher,
            PasswordVerifier passwordVerifier,
            Clock clock) {
        return new UserService(userRepository, passwordHasher, passwordVerifier, clock);
    }
}
