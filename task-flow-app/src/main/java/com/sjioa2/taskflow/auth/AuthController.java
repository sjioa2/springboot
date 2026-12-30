package com.sjioa2.taskflow.auth;

import com.sjioa2.taskflow.api.ApiResponse;
import com.sjioa2.taskflow.api.auth.ChangePasswordRequest;
import com.sjioa2.taskflow.api.auth.LoginRequest;
import com.sjioa2.taskflow.api.auth.LoginResponse;
import com.sjioa2.taskflow.api.auth.LogoutResponse;
import com.sjioa2.taskflow.api.auth.UpdateCurrentUserRequest;
import com.sjioa2.taskflow.api.user.UserResponse;
import com.sjioa2.taskflow.core.auth.AuthService;
import com.sjioa2.taskflow.core.auth.AuthSession;
import com.sjioa2.taskflow.core.user.UpdateUserProfileCommand;
import com.sjioa2.taskflow.core.user.User;
import com.sjioa2.taskflow.core.user.UserService;
import com.sjioa2.taskflow.user.UserResponseMapper;
import jakarta.validation.Valid;
import org.springframework.http.CacheControl;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.UUID;

@RestController
@RequestMapping("/api/auth")
public class AuthController {
    private final AuthService authService;
    private final UserService userService;

    public AuthController(AuthService authService, UserService userService) {
        this.authService = authService;
        this.userService = userService;
    }

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        AuthSession session = authService.login(request.username(), request.password());
        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .body(new LoginResponse(session.token(), "5 minutes"));
    }

    @PostMapping("/logout")
    public ResponseEntity<LogoutResponse> logout(Authentication authentication) {
        if (!(authentication.getCredentials() instanceof String token)) {
            throw new IllegalStateException("Authenticated bearer token is missing");
        }
        authService.logout(token);
        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .body(new LogoutResponse("Logged out successfully"));
    }

    @PostMapping("/change-password")
    public ResponseEntity<ApiResponse<UserResponse>> changePassword(
            Authentication authentication, @Valid @RequestBody ChangePasswordRequest request) {
        User user = userService.changePassword(
                currentUserId(authentication), request.currentPassword(), request.newPassword());
        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .body(ApiResponse.success("Password changed successfully", UserResponseMapper.toResponse(user)));
    }

    @GetMapping("/me")
    public ResponseEntity<ApiResponse<UserResponse>> currentUser(Authentication authentication) {
        User user = userService.findById(currentUserId(authentication));
        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .body(ApiResponse.success("User retrieved successfully", UserResponseMapper.toResponse(user)));
    }

    @PutMapping("/me")
    public ResponseEntity<ApiResponse<UserResponse>> updateCurrentUser(
            Authentication authentication, @Valid @RequestBody UpdateCurrentUserRequest request) {
        User user = userService.updateProfile(
                currentUserId(authentication),
                new UpdateUserProfileCommand(
                        request.displayName(),
                        request.timeZone(),
                        request.locale(),
                        request.theme(),
                        request.emailNotificationsEnabled(),
                        request.pushNotificationsEnabled()));
        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .body(ApiResponse.success("User updated successfully", UserResponseMapper.toResponse(user)));
    }

    @PostMapping("/me/onboarding")
    public ResponseEntity<ApiResponse<UserResponse>> completeOnboarding(Authentication authentication) {
        User user = userService.completeOnboarding(currentUserId(authentication));
        return ResponseEntity.ok()
                .cacheControl(CacheControl.noStore())
                .body(ApiResponse.success("Onboarding completed successfully", UserResponseMapper.toResponse(user)));
    }

    private static UUID currentUserId(Authentication authentication) {
        if (authentication.getPrincipal() instanceof UUID userId) {
            return userId;
        }
        throw new IllegalStateException("Authenticated user ID is missing");
    }
}
