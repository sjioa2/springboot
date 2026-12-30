package com.sjioa2.taskflow.auth;

import com.sjioa2.taskflow.api.auth.AuthErrorResponse;
import com.sjioa2.taskflow.core.auth.InvalidCredentialsException;
import com.sjioa2.taskflow.core.user.InvalidCurrentPasswordException;
import com.sjioa2.taskflow.core.user.PasswordMustDifferException;
import org.springframework.http.CacheControl;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class AuthExceptionHandler {
    @ExceptionHandler(InvalidCredentialsException.class)
    public ResponseEntity<AuthErrorResponse> handleInvalidCredentials(InvalidCredentialsException exception) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .cacheControl(CacheControl.noStore())
                .body(new AuthErrorResponse(exception.getMessage()));
    }

    @ExceptionHandler(InvalidCurrentPasswordException.class)
    public ResponseEntity<AuthErrorResponse> handleInvalidCurrentPassword(InvalidCurrentPasswordException exception) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                .cacheControl(CacheControl.noStore())
                .body(new AuthErrorResponse(exception.getMessage()));
    }

    @ExceptionHandler(PasswordMustDifferException.class)
    public ResponseEntity<AuthErrorResponse> handlePasswordMustDiffer(PasswordMustDifferException exception) {
        return ResponseEntity.badRequest()
                .cacheControl(CacheControl.noStore())
                .body(new AuthErrorResponse(exception.getMessage()));
    }
}
