package com.sjioa2.taskflow.auth;

import com.sjioa2.taskflow.api.auth.AuthErrorResponse;
import com.sjioa2.taskflow.core.auth.AuthService;
import com.sjioa2.taskflow.core.auth.AuthSession;
import com.sjioa2.taskflow.core.user.Role;
import com.sjioa2.taskflow.core.user.User;
import com.sjioa2.taskflow.core.user.UserNotFoundException;
import com.sjioa2.taskflow.core.user.UserService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;
import tools.jackson.databind.ObjectMapper;

import java.io.IOException;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;

@Component
public class AuthTokenFilter extends OncePerRequestFilter {
    static final String INVALID_SESSION_MESSAGE = "Session expired due to inactivity or invalid token";

    private final AuthService authService;
    private final UserService userService;
    private final ObjectMapper objectMapper;

    public AuthTokenFilter(AuthService authService, UserService userService, ObjectMapper objectMapper) {
        this.authService = authService;
        this.userService = userService;
        this.objectMapper = objectMapper;
    }

    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) {
        String path = requestPath(request);
        return !path.startsWith("/api/") || path.equals("/api/auth/login");
    }

    @Override
    protected void doFilterInternal(
            HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        String authorization = request.getHeader(HttpHeaders.AUTHORIZATION);
        if (authorization == null || !authorization.regionMatches(true, 0, "Bearer ", 0, 7)) {
            filterChain.doFilter(request, response);
            return;
        }

        String token = authorization.substring(7).trim();
        Optional<AuthSession> session = token.isEmpty() ? Optional.empty() : authService.authenticate(token);
        if (session.isEmpty()) {
            SecurityContextHolder.clearContext();
            writeUnauthorized(response);
            return;
        }

        SecurityContext context = SecurityContextHolder.createEmptyContext();
        AuthSession activeSession = session.orElseThrow();
        User user;
        try {
            user = userService.findById(activeSession.userId());
        } catch (UserNotFoundException _) {
            authService.logout(token);
            SecurityContextHolder.clearContext();
            writeUnauthorized(response);
            return;
        }
        if (user.mustChangePassword() && !isAllowedDuringPasswordChange(request)) {
            writePasswordChangeRequired(response);
            return;
        }
        Set<SimpleGrantedAuthority> authorities = user.roles().stream()
                .map(Role::name)
                .map(role -> new SimpleGrantedAuthority("ROLE_" + role))
                .collect(Collectors.toUnmodifiableSet());
        context.setAuthentication(
                new UsernamePasswordAuthenticationToken(activeSession.userId(), activeSession.token(), authorities));
        SecurityContextHolder.setContext(context);
        filterChain.doFilter(request, response);
    }

    private void writeUnauthorized(HttpServletResponse response) throws IOException {
        response.setStatus(HttpServletResponse.SC_UNAUTHORIZED);
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setHeader(HttpHeaders.CACHE_CONTROL, "no-store");
        objectMapper.writeValue(response.getWriter(), new AuthErrorResponse(INVALID_SESSION_MESSAGE));
    }

    private static boolean isAllowedDuringPasswordChange(HttpServletRequest request) {
        String path = requestPath(request);
        return (path.equals("/api/auth/me") && request.getMethod().equals("GET"))
                || (path.equals("/api/auth/change-password") && request.getMethod().equals("POST"))
                || (path.equals("/api/auth/logout") && request.getMethod().equals("POST"));
    }

    private static String requestPath(HttpServletRequest request) {
        return request.getRequestURI().substring(request.getContextPath().length());
    }

    private void writePasswordChangeRequired(HttpServletResponse response) throws IOException {
        response.setStatus(HttpServletResponse.SC_FORBIDDEN);
        response.setContentType(MediaType.APPLICATION_JSON_VALUE);
        response.setHeader(HttpHeaders.CACHE_CONTROL, "no-store");
        objectMapper.writeValue(response.getWriter(), new AuthErrorResponse("Password change required"));
    }
}
