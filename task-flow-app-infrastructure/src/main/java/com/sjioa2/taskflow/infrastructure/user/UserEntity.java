package com.sjioa2.taskflow.infrastructure.user;

import com.sjioa2.taskflow.core.user.Role;
import com.sjioa2.taskflow.core.user.User;
import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.Table;
import org.jspecify.annotations.Nullable;

import java.time.OffsetDateTime;
import java.util.HashSet;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;

@Entity
@Table(name = "users")
public class UserEntity {
    @Id
    @Column(name = "id", nullable = false)
    private @Nullable UUID id;

    @Column(name = "email", nullable = false, length = 320)
    private @Nullable String email;

    @Column(name = "display_name", nullable = false, length = 100)
    private @Nullable String displayName;

    @Column(name = "password_hash", nullable = false, length = 512)
    private @Nullable String passwordHash;

    @Column(name = "status", nullable = false)
    private int status;

    @Column(name = "time_zone", nullable = false, length = 100)
    private @Nullable String timeZone;

    @Column(name = "locale", nullable = false, length = 35)
    private @Nullable String locale;

    @Column(name = "theme", nullable = false, length = 35)
    private @Nullable String theme;

    @Column(name = "email_notifications_enabled", nullable = false)
    private boolean emailNotificationsEnabled;

    @Column(name = "push_notifications_enabled", nullable = false)
    private boolean pushNotificationsEnabled;

    @Column(name = "must_change_password", nullable = false)
    private boolean mustChangePassword;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "user_roles", joinColumns = @JoinColumn(name = "user_id"))
    @Column(name = "role_code", nullable = false, length = 32)
    @Enumerated(EnumType.STRING)
    private Set<Role> roles = new HashSet<>();

    @Column(name = "onboarding_completed_at")
    private @Nullable OffsetDateTime onboardingCompletedAt;

    @Column(name = "created_at", nullable = false)
    private @Nullable OffsetDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private @Nullable OffsetDateTime updatedAt;

    @SuppressWarnings("unused")
    protected UserEntity() {
    }

    UserEntity(User user) {
        id = user.id();
        email = user.email();
        displayName = user.displayName();
        passwordHash = user.passwordHash();
        status = user.status();
        timeZone = user.timeZone();
        locale = user.locale();
        theme = user.theme();
        emailNotificationsEnabled = user.emailNotificationsEnabled();
        pushNotificationsEnabled = user.pushNotificationsEnabled();
        mustChangePassword = user.mustChangePassword();
        roles = new HashSet<>(user.roles());
        onboardingCompletedAt = user.onboardingCompletedAt();
        createdAt = user.createdAt();
        updatedAt = user.updatedAt();
    }

    User toDomain() {
        return new User(
                Objects.requireNonNull(id, "id"),
                Objects.requireNonNull(email, "email"),
                Objects.requireNonNull(displayName, "displayName"),
                Objects.requireNonNull(passwordHash, "passwordHash"),
                status,
                Objects.requireNonNull(timeZone, "timeZone"),
                Objects.requireNonNull(locale, "locale"),
                Objects.requireNonNull(theme, "theme"),
                emailNotificationsEnabled,
                pushNotificationsEnabled,
                mustChangePassword,
                Set.copyOf(roles),
                onboardingCompletedAt,
                Objects.requireNonNull(createdAt, "createdAt"),
                Objects.requireNonNull(updatedAt, "updatedAt"));
    }
}
