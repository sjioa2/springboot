package com.sjioa2.taskflow.infrastructure.user;

import com.sjioa2.taskflow.core.user.PasswordHasher;
import com.sjioa2.taskflow.core.user.Role;
import com.sjioa2.taskflow.core.user.User;
import com.sjioa2.taskflow.core.user.UserRepository;
import org.jspecify.annotations.NullMarked;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.stereotype.Component;

import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.Set;
import java.util.UUID;

@NullMarked
@Component
public class BootstrapSuperAdminInitializer implements ApplicationRunner {
    private static final String BOOTSTRAP_EMAIL = "system@taskflow.com";

    private final UserRepository userRepository;
    private final PasswordHasher passwordHasher;
    private final boolean enabled;
    private final String password;
    private final boolean production;
    private final boolean productionAuthorized;

    public BootstrapSuperAdminInitializer(
            UserRepository userRepository,
            PasswordHasher passwordHasher,
            @Value("${taskflow.bootstrap-admin.enabled:true}") boolean enabled,
            @Value("${taskflow.bootstrap-admin.password:}") String password,
            @Value("${taskflow.bootstrap-admin.production:false}") boolean production,
            @Value("${taskflow.bootstrap-admin.production-authorized:false}") boolean productionAuthorized) {
        this.userRepository = userRepository;
        this.passwordHasher = passwordHasher;
        this.enabled = enabled;
        this.password = password;
        this.production = production;
        this.productionAuthorized = productionAuthorized;
    }

    @Override
    public void run(ApplicationArguments arguments) {
        if (!enabled || !userRepository.findAll().isEmpty()) {
            return;
        }
        if (production && !productionAuthorized) {
            throw new IllegalStateException("Production bootstrap requires explicit authorization");
        }
        if (password.isBlank()) {
            throw new IllegalStateException(
                    "Set TASKFLOW_BOOTSTRAP_ADMIN_PASSWORD to a unique initial password before startup");
        }
        if (password.length() < 12 || password.length() > 128) {
            throw new IllegalStateException("The bootstrap password must be between 12 and 128 characters");
        }

        OffsetDateTime now = OffsetDateTime.now(ZoneOffset.UTC);
        User bootstrapAdmin = new User(
                UUID.randomUUID(),
                BOOTSTRAP_EMAIL,
                "Super Admin",
                passwordHasher.hash(password),
                1,
                "UTC",
                "en-US",
                "system",
                true,
                true,
                true,
                Set.of(Role.SUPER_ADMIN),
                null,
                now,
                now);
        userRepository.save(bootstrapAdmin);
    }
}

