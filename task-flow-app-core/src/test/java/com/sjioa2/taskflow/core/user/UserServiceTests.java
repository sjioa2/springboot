package com.sjioa2.taskflow.core.user;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;
import org.junit.jupiter.api.Test;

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
                null));

        assertEquals("user@example.com", user.email());
        assertEquals("hashed:a-strong-password", user.passwordHash());
        assertEquals("UTC", user.timeZone());
        assertEquals("en-US", user.locale());
        assertEquals("system", user.theme());
        assertTrue(user.emailNotificationsEnabled());
        assertTrue(user.pushNotificationsEnabled());
        assertEquals(user.createdAt(), user.updatedAt());
    }

    @Test
    void rejectsDuplicateEmailWithoutCreatingSecondUser() {
        CreateUserCommand command = createCommand("USER@example.com");
        service.create(command);

        assertThrows(EmailAlreadyExistsException.class, () -> service.create(createCommand("user@example.com")));
        assertEquals(1, service.findAll().size());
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
                null));

        assertEquals(created.passwordHash(), updated.passwordHash());
        assertEquals(created.createdAt(), updated.createdAt());
        assertEquals("new@example.com", updated.email());
        assertEquals(2, updated.role());
    }

    @Test
    void returnsNotFoundWhenDeletingUnknownUser() {
        assertThrows(UserNotFoundException.class, () -> service.delete(UUID.randomUUID()));
    }

    private static CreateUserCommand createCommand(String email) {
        return new CreateUserCommand(email, "Test User", "a-strong-password", 1, 1, null, null, null, null, null);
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
