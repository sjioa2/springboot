package com.sjioa2.taskflow.user;

import com.sjioa2.taskflow.core.user.PasswordHasher;
import com.sjioa2.taskflow.core.user.UserRepository;
import com.sjioa2.taskflow.core.user.UserService;
import java.time.Clock;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class UserConfiguration {
    @Bean
    UserService userService(UserRepository userRepository, PasswordHasher passwordHasher) {
        return new UserService(userRepository, passwordHasher, Clock.systemUTC());
    }
}
