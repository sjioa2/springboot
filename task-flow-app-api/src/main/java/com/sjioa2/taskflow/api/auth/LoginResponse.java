package com.sjioa2.taskflow.api.auth;

public record LoginResponse(String token, String expiresAfterInactivity) {
}
