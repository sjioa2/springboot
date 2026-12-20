package com.sjioa2.taskflow.user;

import com.sjioa2.taskflow.api.ApiResponse;
import com.sjioa2.taskflow.api.user.CreateUserRequest;
import com.sjioa2.taskflow.api.user.UpdateUserRequest;
import com.sjioa2.taskflow.api.user.UserResponse;
import com.sjioa2.taskflow.core.user.CreateUserCommand;
import com.sjioa2.taskflow.core.user.UpdateUserCommand;
import com.sjioa2.taskflow.core.user.User;
import com.sjioa2.taskflow.core.user.UserService;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.ExampleObject;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import java.util.UUID;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/users")
@Tag(name = "User")
public class UserController {
    private final UserService userService;

    public UserController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<UserResponse>>> findAll() {
        List<UserResponse> users = userService.findAll().stream().map(UserController::toResponse).toList();
        return ResponseEntity.ok(ApiResponse.success("Users retrieved successfully", users));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<UserResponse>> findById(@PathVariable UUID id) {
        UserResponse user = toResponse(userService.findById(id));
        return ResponseEntity.ok(ApiResponse.success("User retrieved successfully", user));
    }

    @PostMapping
    @io.swagger.v3.oas.annotations.parameters.RequestBody(
            content = @Content(
                    mediaType = "application/json",
                    examples = @ExampleObject(
                            name = "Sample developer",
                            summary = "Valid sample user",
                            value = """
                                    {
                                      "email": "developer@example.com",
                                      "password": "SampleDev123!",
                                      "displayName": "Sample Developer",
                                      "role": 1,
                                      "status": 1,
                                      "timeZone": "UTC",
                                      "locale": "en-US",
                                      "theme": "system",
                                      "emailNotificationsEnabled": true,
                                      "pushNotificationsEnabled": true
                                    }
                                    """)))
    public ResponseEntity<ApiResponse<UserResponse>> create(@Valid @RequestBody CreateUserRequest request) {
        User user = userService.create(new CreateUserCommand(
                request.email(),
                request.displayName(),
                request.password(),
                request.role(),
                request.status(),
                request.timeZone(),
                request.locale(),
                request.theme(),
                request.emailNotificationsEnabled(),
                request.pushNotificationsEnabled()));
        return ResponseEntity.created(URI.create("/api/users/" + user.id()))
                .body(ApiResponse.success("User created successfully", toResponse(user)));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<UserResponse>> update(
            @Parameter(description = "Use the UUID returned by POST /api/users") @PathVariable UUID id,
            @Valid @RequestBody
                    @io.swagger.v3.oas.annotations.parameters.RequestBody(
                            content = @Content(
                                    mediaType = "application/json",
                                    examples = @ExampleObject(
                                            name = "Sample developer update",
                                            summary = "Valid profile update; preserves the current password",
                                            value = """
                                                    {
                                                      "email": "developer@example.com",
                                                      "displayName": "Sample Developer",
                                                      "role": 1,
                                                      "status": 1,
                                                      "timeZone": "UTC",
                                                      "locale": "en-US",
                                                      "theme": "dark",
                                                      "emailNotificationsEnabled": true,
                                                      "pushNotificationsEnabled": true
                                                    }
                                                    """)))
                    UpdateUserRequest request) {
        User user = userService.update(id, new UpdateUserCommand(
                request.email(),
                request.displayName(),
                request.role(),
                request.status(),
                request.timeZone(),
                request.locale(),
                request.theme(),
                request.emailNotificationsEnabled(),
                request.pushNotificationsEnabled(),
                request.password()));
        return ResponseEntity.ok(ApiResponse.success("User updated successfully", toResponse(user)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> delete(@PathVariable UUID id) {
        userService.delete(id);
        return ResponseEntity.ok(ApiResponse.success("User deleted successfully"));
    }

    private static UserResponse toResponse(User user) {
        return new UserResponse(
                user.id(),
                user.email(),
                user.displayName(),
                user.role(),
                user.status(),
                user.timeZone(),
                user.locale(),
                user.theme(),
                user.emailNotificationsEnabled(),
                user.pushNotificationsEnabled(),
                user.createdAt(),
                user.updatedAt());
    }
}
