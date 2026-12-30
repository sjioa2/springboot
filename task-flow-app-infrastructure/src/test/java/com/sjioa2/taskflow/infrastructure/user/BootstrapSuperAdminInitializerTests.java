package com.sjioa2.taskflow.infrastructure.user;

import com.sjioa2.taskflow.core.user.Role;
import com.sjioa2.taskflow.core.user.User;
import com.sjioa2.taskflow.core.user.UserRepository;
import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.boot.ApplicationArguments;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class BootstrapSuperAdminInitializerTests {
    private static final String BOOTSTRAP_PASSWORD = "test-only-initial-password";

    private final UserRepository userRepository = mock(UserRepository.class);
    private final ApplicationArguments arguments = mock(ApplicationArguments.class);

    @Test
    void createsSuperAdminWhenDatabaseHasNoUsers() {
        when(userRepository.findAll()).thenReturn(List.of());
        BootstrapSuperAdminInitializer initializer = initializer(BOOTSTRAP_PASSWORD, false);

        initializer.run(arguments);

        ArgumentCaptor<User> userCaptor = ArgumentCaptor.forClass(User.class);
        verify(userRepository).save(userCaptor.capture());
        User created = userCaptor.getValue();
        assertEquals("system@taskflow.com", created.email());
        assertEquals("Super Admin", created.displayName());
        assertEquals("hashed:" + BOOTSTRAP_PASSWORD, created.passwordHash());
        assertEquals(1, created.status());
        assertTrue(created.mustChangePassword());
        assertEquals(Set.of(Role.SUPER_ADMIN), created.roles());
    }

    @Test
    void doesNotChangeExistingUsers() {
        when(userRepository.findAll()).thenReturn(List.of(existingUser()));

        initializer("", false).run(arguments);

        verify(userRepository, never()).save(org.mockito.ArgumentMatchers.any());
    }

    @Test
    void doesNotQueryOrCreateUsersWhenBootstrapIsDisabled() {
        new BootstrapSuperAdminInitializer(
                        userRepository, rawPassword -> "hashed:" + rawPassword, false, "", false, false)
                .run(arguments);

        verify(userRepository, never()).findAll();
        verify(userRepository, never()).save(org.mockito.ArgumentMatchers.any());
    }

    @Test
    void requiresStrongProvisionedPasswordForAnEmptyDatabase() {
        when(userRepository.findAll()).thenReturn(List.of());

        BootstrapSuperAdminInitializer initializer = initializer("", false);
        IllegalStateException failure = assertThrows(IllegalStateException.class, () -> initializer.run(arguments));

        assertTrue(failure.getMessage().contains("TASKFLOW_BOOTSTRAP_ADMIN_PASSWORD"));
        verify(userRepository, never()).save(org.mockito.ArgumentMatchers.any());
    }

    @Test
    void refusesProductionBootstrapWithoutExplicitAuthorization() {
        when(userRepository.findAll()).thenReturn(List.of());

        BootstrapSuperAdminInitializer initializer = initializer(BOOTSTRAP_PASSWORD, true);
        assertThrows(IllegalStateException.class, () -> initializer.run(arguments));
        verify(userRepository, never()).save(org.mockito.ArgumentMatchers.any());
    }

    private BootstrapSuperAdminInitializer initializer(String password, boolean production) {
        return new BootstrapSuperAdminInitializer(
                userRepository, rawPassword -> "hashed:" + rawPassword, true, password, production, false);
    }

    private static User existingUser() {
        OffsetDateTime now = OffsetDateTime.parse("2026-01-01T00:00:00Z");
        return new User(
                UUID.randomUUID(),
                "existing@example.com",
                "Existing User",
                "existing-hash",
                1,
                "UTC",
                "en-US",
                "system",
                true,
                true,
                false,
                Set.of(Role.END_USER),
                null,
                now,
                now);
    }
}

