package com.sjioa2.taskflow.core.user;

import java.time.Clock;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

public class UserService {
    private final UserRepository userRepository;
    private final PasswordHasher passwordHasher;
    private final Clock clock;

    public UserService(UserRepository userRepository, PasswordHasher passwordHasher, Clock clock) {
        this.userRepository = userRepository;
        this.passwordHasher = passwordHasher;
        this.clock = clock;
    }

    public List<User> findAll() {
        return List.copyOf(userRepository.findAll());
    }

    public User findById(UUID id) {
        return userRepository.findById(id).orElseThrow(() -> new UserNotFoundException(id));
    }

    public User create(CreateUserCommand command) {
        String email = normalizeEmail(command.email());
        ensureEmailAvailable(email);

        OffsetDateTime now = OffsetDateTime.now(clock);
        User user = new User(
                UUID.randomUUID(),
                email,
                command.displayName().trim(),
                passwordHasher.hash(command.password()),
                command.role(),
                command.status(),
                defaultIfBlank(command.timeZone(), "UTC"),
                defaultIfBlank(command.locale(), "en-US"),
                defaultIfBlank(command.theme(), "system"),
                command.emailNotificationsEnabled() == null || command.emailNotificationsEnabled(),
                command.pushNotificationsEnabled() == null || command.pushNotificationsEnabled(),
                now,
                now);
        return userRepository.save(user);
    }

    public User update(UUID id, UpdateUserCommand command) {
        User existing = findById(id);
        String email = normalizeEmail(command.email());
        userRepository.findByEmail(email)
                .filter(user -> !user.id().equals(id))
                .ifPresent(user -> {
                    throw new EmailAlreadyExistsException(email);
                });

        User updated = new User(
                existing.id(),
                email,
                command.displayName().trim(),
                command.password() == null ? existing.passwordHash() : passwordHasher.hash(command.password()),
                command.role(),
                command.status(),
                command.timeZone().trim(),
                command.locale().trim(),
                command.theme().trim(),
                command.emailNotificationsEnabled(),
                command.pushNotificationsEnabled(),
                existing.createdAt(),
                OffsetDateTime.now(clock));
        return userRepository.save(updated);
    }

    public void delete(UUID id) {
        findById(id);
        userRepository.deleteById(id);
    }

    private void ensureEmailAvailable(String email) {
        if (userRepository.findByEmail(email).isPresent()) {
            throw new EmailAlreadyExistsException(email);
        }
    }

    private static String normalizeEmail(String email) {
        return email.trim().toLowerCase(Locale.ROOT);
    }

    private static String defaultIfBlank(String value, String defaultValue) {
        return value == null || value.isBlank() ? defaultValue : value.trim();
    }
}
