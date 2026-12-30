package com.sjioa2.taskflow.core.user;

import org.jspecify.annotations.Nullable;

import java.time.Clock;
import java.time.OffsetDateTime;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.UUID;

public class UserService {
    private final UserRepository userRepository;
    private final PasswordHasher passwordHasher;
    private final PasswordVerifier passwordVerifier;
    private final Clock clock;

    public UserService(
            UserRepository userRepository, PasswordHasher passwordHasher, PasswordVerifier passwordVerifier, Clock clock) {
        this.userRepository = userRepository;
        this.passwordHasher = passwordHasher;
        this.passwordVerifier = passwordVerifier;
        this.clock = clock;
    }

    public List<User> findAll() {
        return List.copyOf(userRepository.findAll());
    }

    public User findById(UUID id) {
        return userRepository.findById(id).orElseThrow(() -> new UserNotFoundException(id));
    }

    public User create(CreateUserCommand command) {
        Set<Role> roles = requireRoles(command.roles());
        String email = normalizeEmail(command.email());
        ensureEmailAvailable(email);

        OffsetDateTime now = OffsetDateTime.now(clock);
        User user = new User(
                UUID.randomUUID(),
                email,
                command.displayName().trim(),
                passwordHasher.hash(command.password()),
                command.status(),
                defaultIfBlank(command.timeZone(), "UTC"),
                defaultIfBlank(command.locale(), "en-US"),
                defaultIfBlank(command.theme(), "system"),
                command.emailNotificationsEnabled() == null || command.emailNotificationsEnabled(),
                command.pushNotificationsEnabled() == null || command.pushNotificationsEnabled(),
                false,
                roles,
                null,
                now,
                now);
        return userRepository.save(user);
    }

    public User update(UUID id, UpdateUserCommand command) {
        Set<Role> roles = requireRoles(command.roles());
        User existing = findById(id);
        String email = normalizeEmail(command.email());
        if (userRepository.findByEmail(email).filter(user -> !user.id().equals(id)).isPresent()) {
            throw new EmailAlreadyExistsException(email);
        }

        User updated = new User(
                existing.id(),
                email,
                command.displayName().trim(),
                command.password() == null ? existing.passwordHash() : passwordHasher.hash(command.password()),
                command.status(),
                command.timeZone().trim(),
                command.locale().trim(),
                command.theme().trim(),
                command.emailNotificationsEnabled(),
                command.pushNotificationsEnabled(),
                existing.mustChangePassword(),
                roles,
                existing.onboardingCompletedAt(),
                existing.createdAt(),
                OffsetDateTime.now(clock));
        return userRepository.save(updated);
    }

    public User updateProfile(UUID id, UpdateUserProfileCommand command) {
        User existing = findById(id);
        User updated = new User(
                existing.id(),
                existing.email(),
                command.displayName().trim(),
                existing.passwordHash(),
                existing.status(),
                command.timeZone().trim(),
                command.locale().trim(),
                command.theme().trim(),
                command.emailNotificationsEnabled(),
                command.pushNotificationsEnabled(),
                existing.mustChangePassword(),
                existing.roles(),
                existing.onboardingCompletedAt(),
                existing.createdAt(),
                OffsetDateTime.now(clock));
        return userRepository.save(updated);
    }

    public User completeOnboarding(UUID id) {
        User existing = findById(id);
        if (existing.onboardingCompletedAt() != null) {
            return existing;
        }
        OffsetDateTime now = OffsetDateTime.now(clock);
        User updated = new User(
                existing.id(),
                existing.email(),
                existing.displayName(),
                existing.passwordHash(),
                existing.status(),
                existing.timeZone(),
                existing.locale(),
                existing.theme(),
                existing.emailNotificationsEnabled(),
                existing.pushNotificationsEnabled(),
                existing.mustChangePassword(),
                existing.roles(),
                now,
                existing.createdAt(),
                now);
        return userRepository.save(updated);
    }

    public User changePassword(UUID id, String currentPassword, String newPassword) {
        User existing = findById(id);
        if (!passwordVerifier.matches(currentPassword, existing.passwordHash())) {
            throw new InvalidCurrentPasswordException();
        }
        if (passwordVerifier.matches(newPassword, existing.passwordHash())) {
            throw new PasswordMustDifferException();
        }

        User updated = new User(
                existing.id(),
                existing.email(),
                existing.displayName(),
                passwordHasher.hash(newPassword),
                existing.status(),
                existing.timeZone(),
                existing.locale(),
                existing.theme(),
                existing.emailNotificationsEnabled(),
                existing.pushNotificationsEnabled(),
                false,
                existing.roles(),
                existing.onboardingCompletedAt(),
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

    private static Set<Role> requireRoles(Set<Role> roles) {
        if (roles.isEmpty()) {
            throw new IllegalArgumentException("At least one role must be assigned");
        }
        return Set.copyOf(roles);
    }

    private static String defaultIfBlank(@Nullable String value, String defaultValue) {
        return value == null || value.isBlank() ? defaultValue : value.trim();
    }
}
