package com.sjioa2.taskflow.auth;

import com.sjioa2.taskflow.core.auth.AuthService;
import com.sjioa2.taskflow.core.auth.AuthSession;
import com.sjioa2.taskflow.core.auth.InvalidCredentialsException;
import com.sjioa2.taskflow.core.user.CreateUserCommand;
import com.sjioa2.taskflow.core.user.Role;
import com.sjioa2.taskflow.core.user.User;
import com.sjioa2.taskflow.core.user.UserService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.autoconfigure.ImportAutoConfiguration;
import org.springframework.boot.security.autoconfigure.SecurityAutoConfiguration;
import org.springframework.boot.security.autoconfigure.web.servlet.SecurityFilterAutoConfiguration;
import org.springframework.boot.security.autoconfigure.web.servlet.ServletWebSecurityAutoConfiguration;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.OffsetDateTime;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.atomic.AtomicBoolean;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.hamcrest.Matchers.nullValue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(controllers = {AuthController.class, com.sjioa2.taskflow.user.UserController.class})
@ImportAutoConfiguration({
        SecurityAutoConfiguration.class,
        SecurityFilterAutoConfiguration.class,
        ServletWebSecurityAutoConfiguration.class
})
@Import({SecurityConfiguration.class, AuthTokenFilter.class, ApiAuthenticationEntryPoint.class, AuthExceptionHandler.class})
class AuthControllerTests {
    private static final String TOKEN = "sample-token";
    private static final AuthSession SESSION = new AuthSession(
            TOKEN, UUID.randomUUID(), "person@example.com", OffsetDateTime.parse("2026-01-01T00:00:00Z"));

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private AuthService authService;

    @MockitoBean
    private UserService userService;

    @Test
    void invalidCredentialsAdviceReturnsUnauthorizedWithoutCaching() {
        var response = new AuthExceptionHandler().handleInvalidCredentials(new InvalidCredentialsException());

        assertEquals(HttpStatus.UNAUTHORIZED, response.getStatusCode());
        assertEquals("no-store", response.getHeaders().getFirst(HttpHeaders.CACHE_CONTROL));
    }

    @Test
    void loginReturnsTokenAndInactivityTimeout() throws Exception {
        when(authService.login("person@example.com", "password")).thenReturn(SESSION);

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"username":"person@example.com","password":"password"}
                                """))
                .andExpect(status().isOk())
                .andExpect(header().string("Cache-Control", "no-store"))
                .andExpect(jsonPath("$.token").value(TOKEN))
                .andExpect(jsonPath("$.expiresAfterInactivity").value("5 minutes"));
    }

    @Test
    void invalidCredentialsReturnUnauthorized() throws Exception {
        when(authService.login(any(), any())).thenThrow(new InvalidCredentialsException());

        mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {"username":"person@example.com","password":"incorrect"}
                                """))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.error").value("Invalid username/email or password"));
    }

    @Test
    void logoutInvalidatesBearerTokenAndProtectedApiRequiresAuthentication() throws Exception {
        AtomicBoolean active = new AtomicBoolean(true);
        when(authService.authenticate(TOKEN))
                .thenAnswer(_ -> active.get() ? Optional.of(SESSION) : Optional.empty());
        when(userService.findAll()).thenReturn(List.of());
        when(userService.findById(SESSION.userId())).thenReturn(user());
        doAnswer(_ -> {
            active.set(false);
            return null;
        })
                .when(authService)
                .logout(TOKEN);

        mockMvc.perform(get("/api/users"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.error").value(AuthTokenFilter.INVALID_SESSION_MESSAGE));

        mockMvc.perform(get("/api/users").header("Authorization", "Bearer " + TOKEN))
                .andExpect(status().isOk());
        verify(authService).authenticate(TOKEN);

        mockMvc.perform(post("/api/auth/logout").header("Authorization", "Bearer " + TOKEN))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Logged out successfully"));

        mockMvc.perform(get("/api/users").header("Authorization", "Bearer " + TOKEN))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.error").value(AuthTokenFilter.INVALID_SESSION_MESSAGE));
    }

    @Test
    void currentUserEndpointUsesTheAuthenticatedSessionUserId() throws Exception {
        when(authService.authenticate(TOKEN)).thenReturn(Optional.of(SESSION));
        when(userService.findById(SESSION.userId())).thenReturn(user());

        mockMvc.perform(get("/api/auth/me").header("Authorization", "Bearer " + TOKEN))
                .andExpect(status().isOk())
                .andExpect(header().string("Cache-Control", "no-store"))
                .andExpect(jsonPath("$.data.id").value(SESSION.userId().toString()))
                .andExpect(jsonPath("$.data.email").value("person@example.com"))
                .andExpect(jsonPath("$.data.role").doesNotExist())
                .andExpect(jsonPath("$.data.roles").exists())
                .andExpect(jsonPath("$.data.status").value(42))
                .andExpect(jsonPath("$.data.mustChangePassword").value(false))
                .andExpect(jsonPath("$.data.onboardingCompletedAt").value(nullValue()));

        verify(userService, times(2)).findById(SESSION.userId());
    }

    @Test
    void profileUpdateAndOnboardingCompletionUseCurrentSessionUserId() throws Exception {
        when(authService.authenticate(TOKEN)).thenReturn(Optional.of(SESSION));
        when(userService.findById(SESSION.userId())).thenReturn(user());
        when(userService.updateProfile(eq(SESSION.userId()), any())).thenReturn(user());
        when(userService.completeOnboarding(SESSION.userId())).thenReturn(user());

        mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put("/api/auth/me")
                        .header("Authorization", "Bearer " + TOKEN)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "displayName":"Updated Person",
                                  "timeZone":"UTC",
                                  "locale":"en-US",
                                  "theme":"system",
                                  "emailNotificationsEnabled":true,
                                  "pushNotificationsEnabled":false
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.role").doesNotExist())
                .andExpect(jsonPath("$.data.status").value(42));

        mockMvc.perform(post("/api/auth/me/onboarding").header("Authorization", "Bearer " + TOKEN))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.message").value("Onboarding completed successfully"));

        verify(userService).updateProfile(eq(SESSION.userId()), any());
        verify(userService).completeOnboarding(SESSION.userId());
    }

    @Test
    void regularUsersCannotEnumerateOtherUsers() throws Exception {
        when(authService.authenticate(TOKEN)).thenReturn(Optional.of(SESSION));
        when(userService.findById(SESSION.userId())).thenReturn(userWithRoles(Set.of(Role.END_USER)));

        mockMvc.perform(get("/api/users").header("Authorization", "Bearer " + TOKEN))
                .andExpect(status().isForbidden());
    }

    @Test
    void administratorsCanReadUsersButCannotChangeAssignedRoles() throws Exception {
        when(authService.authenticate(TOKEN)).thenReturn(Optional.of(SESSION));
        when(userService.findById(SESSION.userId())).thenReturn(userWithRoles(Set.of(Role.ADMIN, Role.END_USER)));
        when(userService.findAll()).thenReturn(List.of(user()));

        mockMvc.perform(get("/api/users").header("Authorization", "Bearer " + TOKEN))
                .andExpect(status().isOk());

        mockMvc.perform(post("/api/users").header("Authorization", "Bearer " + TOKEN)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isForbidden());
    }

    @Test
    void endUsersCanStillReadTheirOwnProfile() throws Exception {
        when(authService.authenticate(TOKEN)).thenReturn(Optional.of(SESSION));
        when(userService.findById(SESSION.userId())).thenReturn(userWithRoles(Set.of(Role.END_USER)));

        mockMvc.perform(get("/api/auth/me").header("Authorization", "Bearer " + TOKEN))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.roles[0]").value("END_USER"));
    }

    @Test
    void forcedPasswordChangeRestrictsApiUntilThePasswordIsChanged() throws Exception {
        when(authService.authenticate(TOKEN)).thenReturn(Optional.of(SESSION));
        when(userService.findById(SESSION.userId()))
                .thenReturn(userWithPasswordChange(true, Set.of(Role.SUPER_ADMIN)));
        when(userService.changePassword(SESSION.userId(), "test-only-current-password", "a-new-strong-password"))
                .thenReturn(userWithPasswordChange(false, Set.of(Role.SUPER_ADMIN)));

        mockMvc.perform(get("/api/users").header("Authorization", "Bearer " + TOKEN))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.error").value("Password change required"));

        mockMvc.perform(post("/api/auth/change-password")
                        .header("Authorization", "Bearer " + TOKEN)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "currentPassword":"test-only-current-password",
                                  "newPassword":"a-new-strong-password"
                                }
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.data.mustChangePassword").value(false));

        verify(userService).changePassword(SESSION.userId(), "test-only-current-password", "a-new-strong-password");
    }

    @Test
    void createUserAcceptsMultipleRolesAndRejectsAnEmptyRoleCollection() throws Exception {
        when(authService.authenticate(TOKEN)).thenReturn(Optional.of(SESSION));
        when(userService.findById(SESSION.userId())).thenReturn(userWithRoles(Set.of(Role.SUPER_ADMIN)));
        when(userService.create(any())).thenReturn(userWithRoles(Set.of(Role.SUPER_ADMIN, Role.ADMIN)));

        mockMvc.perform(post("/api/users")
                        .header("Authorization", "Bearer " + TOKEN)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "email":"new@example.com",
                                  "password":"a-strong-password",
                                  "displayName":"New User",
                                  "status":1,
                                  "roles":["SUPER_ADMIN","ADMIN"]
                                }
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.data.roles").exists())
                .andExpect(jsonPath("$.data.role").doesNotExist());

        verify(userService).create(argThat((CreateUserCommand command) ->
                command.roles().equals(Set.of(Role.SUPER_ADMIN, Role.ADMIN))));

        mockMvc.perform(post("/api/users")
                        .header("Authorization", "Bearer " + TOKEN)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "email":"empty@example.com",
                                  "password":"a-strong-password",
                                  "displayName":"No Roles",
                                  "status":1,
                                  "roles":[]
                                }
                                """))
                .andExpect(status().isBadRequest());

        mockMvc.perform(post("/api/users")
                        .header("Authorization", "Bearer " + TOKEN)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "email":"invalid-role@example.com",
                                  "password":"a-strong-password",
                                  "displayName":"Invalid Role",
                                  "status":1,
                                  "roles":["INVALID"]
                                }
                                """))
                .andExpect(status().isBadRequest());

        mockMvc.perform(post("/api/users")
                        .header("Authorization", "Bearer " + TOKEN)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                                {
                                  "email":"null-role@example.com",
                                  "password":"a-strong-password",
                                  "displayName":"Null Role",
                                  "status":1,
                                  "roles":[null]
                                }
                                """))
                .andExpect(status().isBadRequest());
    }

    private static User user() {
        return userWithRoles(Set.of(Role.SUPER_ADMIN, Role.ADMIN, Role.DEVELOPER, Role.END_USER));
    }

    private static User userWithRoles(Set<Role> roles) {
        return userWithPasswordChange(false, roles);
    }

    private static User userWithPasswordChange(boolean mustChangePassword, Set<Role> roles) {
        OffsetDateTime timestamp = OffsetDateTime.parse("2026-01-01T00:00:00Z");
        return new User(
                SESSION.userId(),
                "person@example.com",
                "Person",
                "password-hash",
                42,
                "UTC",
                "en-US",
                "system",
                true,
                true,
                mustChangePassword,
                roles,
                null,
                timestamp,
                timestamp);
    }
}
