package com.sjioa2.taskflow.infrastructure.user;

import com.sjioa2.taskflow.core.user.User;
import com.sjioa2.taskflow.core.user.Role;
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
import java.time.OffsetDateTime;
import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

@Entity
@Table(name = "users")
public class UserEntity {
    @Id
    @Column(name = "id", nullable = false)
    private UUID id;

    @Column(name = "email", nullable = false, length = 320)
    private String email;

    @Column(name = "display_name", nullable = false, length = 100)
    private String displayName;

    @Column(name = "password_hash", nullable = false, length = 512)
    private String passwordHash;

    @Column(name = "`role`", nullable = false)
    private int role;

    @Column(name = "status", nullable = false)
    private int status;

    @Column(name = "time_zone", nullable = false, length = 100)
    private String timeZone;

    @Column(name = "locale", nullable = false, length = 35)
    private String locale;

    @Column(name = "theme", nullable = false, length = 35)
    private String theme;

    @Column(name = "email_notifications_enabled", nullable = false)
    private boolean emailNotificationsEnabled;

    @Column(name = "push_notifications_enabled", nullable = false)
    private boolean pushNotificationsEnabled;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "user_roles", joinColumns = @JoinColumn(name = "user_id"))
    @Column(name = "role_code", nullable = false, length = 32)
    @Enumerated(EnumType.STRING)
    private Set<Role> roles = new HashSet<>();

    @Column(name = "onboarding_completed_at")
    private OffsetDateTime onboardingCompletedAt;

    @Column(name = "created_at", nullable = false)
    private OffsetDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private OffsetDateTime updatedAt;

    protected UserEntity() {
    }

    UserEntity(User user) {
        id = user.id();
        email = user.email();
        displayName = user.displayName();
        passwordHash = user.passwordHash();
        role = user.role();
        status = user.status();
        timeZone = user.timeZone();
        locale = user.locale();
        theme = user.theme();
        emailNotificationsEnabled = user.emailNotificationsEnabled();
        pushNotificationsEnabled = user.pushNotificationsEnabled();
        roles = new HashSet<>(user.roles());
        onboardingCompletedAt = user.onboardingCompletedAt();
        createdAt = user.createdAt();
        updatedAt = user.updatedAt();
    }

    User toDomain() {
        return new User(
                id,
                email,
                displayName,
                passwordHash,
                role,
                status,
                timeZone,
                locale,
                theme,
                emailNotificationsEnabled,
                pushNotificationsEnabled,
                Set.copyOf(roles),
                onboardingCompletedAt,
                createdAt,
                updatedAt);
    }
}
