package com.sjioa2.taskflow.core.user;

import org.junit.jupiter.api.Test;

import java.time.Clock;
import java.time.Instant;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class UserServiceTests {
    private static final Clock CLOCK = Clock.fixed(Instant.parse("2026-01-01T00:00:00Z"), ZoneOffset.UTC);

    private final InMemoryUserRepository repository = new InMemoryUserRepository();
    private final UserService service = new UserService(repository, password -> "hashed:" + password, CLOCK);

    @Test
    void createsUserWithHashedPasswordAndPreferenceDefaults() {
        User user = service.create(new CreateUserCommand(
                "USER@example.com",
                "Test User",
                "a-strong-password",
                1,
                1,
                null,
                null,
                null,
                null,
                null,
                null));

        assertEquals("user@example.com", user.email());
        assertEquals("hashed:a-strong-password", user.passwordHash());
        assertEquals("UTC", user.timeZone());
        assertEquals("en-US", user.locale());
        assertEquals("system", user.theme());
        assertTrue(user.emailNotificationsEnabled());
        assertTrue(user.pushNotificationsEnabled());
        assertNull(user.onboardingCompletedAt());
        assertEquals(user.createdAt(), user.updatedAt());
    }

    @Test
    void completesOnboardingOnceAndPreservesAccountRoleAndStatusDuringProfileUpdates() {
        User created = service.create(createCommand("user@example.com"));

        User completed = service.completeOnboarding(created.id());
        User profileUpdated = service.updateProfile(
                created.id(),
                new UpdateUserProfileCommand("Updated User", "Asia/Kolkata", "en-US", "dark", false, true));

        assertEquals(OffsetDateTime.parse("2026-01-01T00:00Z"), completed.onboardingCompletedAt());
        assertEquals(completed.onboardingCompletedAt(), profileUpdated.onboardingCompletedAt());
        assertEquals(created.role(), profileUpdated.role());
        assertEquals(created.status(), profileUpdated.status());
        assertEquals("Updated User", profileUpdated.displayName());
        assertEquals("Asia/Kolkata", profileUpdated.timeZone());
        assertEquals(profileUpdated, service.completeOnboarding(created.id()));
    }

    @Test
    void rejectsDuplicateEmailWithoutCreatingSecondUser() {
        CreateUserCommand command = createCommand("USER@example.com");
        CreateUserCommand duplicateCommand = createCommand("user@example.com");
        service.create(command);

        assertThrows(EmailAlreadyExistsException.class, () -> service.create(duplicateCommand));
        assertEquals(1, service.findAll().size());
    }

    @Test
    void supportsMultipleRolesAndMapsUnknownLegacyRoleToEndUser() {
        User multiRoleUser = service.create(new CreateUserCommand(
                "multi@example.com",
                "Multi Role",
                "a-strong-password",
                3,
                1,
                null,
                null,
                null,
                null,
                null,
                Set.of(Role.DEVELOPER, Role.END_USER)));
        User unknownLegacyRole = service.create(new CreateUserCommand(
                "unknown-role@example.com",
                "Unknown Role",
                "a-strong-password",
                99,
                1,
                null,
                null,
                null,
                null,
                null,
                null));

        assertEquals(Set.of(Role.DEVELOPER, Role.END_USER), multiRoleUser.roles());
        assertEquals(Set.of(Role.END_USER), unknownLegacyRole.roles());
    }

    @Test
    void updateWithoutPasswordPreservesExistingHashAndCreationTime() {
        User created = service.create(createCommand("user@example.com"));

        User updated = service.update(created.id(), new UpdateUserCommand(
                "new@example.com",
                "Updated User",
                2,
                1,
                "America/Los_Angeles",
                "en-US",
                "dark",
                false,
                true,
                Set.of(),
                null));

        assertEquals(created.passwordHash(), updated.passwordHash());
        assertEquals(created.createdAt(), updated.createdAt());
        assertEquals("new@example.com", updated.email());
        assertEquals(2, updated.role());
    }

    @Test
    void returnsNotFoundWhenDeletingUnknownUser() {
        UUID unknownUserId = UUID.randomUUID();
        assertThrows(UserNotFoundException.class, () -> service.delete(unknownUserId));
    }

    private static CreateUserCommand createCommand(String email) {
        return new CreateUserCommand(email, "Test User", "a-strong-password", 4, 1, null, null, null, null, null, null);
    }

    private static class InMemoryUserRepository implements UserRepository {
        private final Map<UUID, User> users = new HashMap<>();

        @Override
        public List<User> findAll() {
            return List.copyOf(users.values());
        }

        @Override
        public Optional<User> findById(UUID id) {
            return Optional.ofNullable(users.get(id));
        }

        @Override
        public Optional<User> findByEmail(String email) {
            return users.values().stream().filter(user -> user.email().equals(email)).findFirst();
        }

        @Override
        public User save(User user) {
            users.put(user.id(), user);
            return user;
        }

        @Override
        public void deleteById(UUID id) {
            users.remove(id);
        }
    }
}
