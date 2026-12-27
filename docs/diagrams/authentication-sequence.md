# Authentication Sequence

## Mermaid diagram

```mermaid
sequenceDiagram
    autonumber
    actor C as Client
    participant S as Spring Security
    participant T as AuthTokenFilter
    participant AC as AuthController
    participant AS as AuthService
    participant PR as Pbkdf2PasswordHasher
    participant UR as UserRepository
    participant DB as SQL Server
    participant SS as InMemoryAuthSessionStore

    rect rgb(240, 248, 255)
        Note over C,SS: Login
        C->>S: POST /api/auth/login<br/>username and password
        S->>S: Validate LoginRequest
        S->>AC: Pass validated request
        AC->>AS: login(username, password)
        AS->>AS: Trim and lowercase email
        AS->>UR: findByEmail(normalizedEmail)
        UR->>DB: SELECT user by email
        DB-->>UR: User or empty result
        UR-->>AS: Optional<User>
        AS->>PR: matches(rawPassword, passwordHash)
        PR-->>AS: Password result
        alt Invalid credentials
            AS-->>AC: Throw InvalidCredentialsException
            AC-->>C: 401 Unauthorized + no-store
        else Valid credentials
            AS->>AS: Create UUID token and AuthSession
            AS->>SS: save(session)
            SS-->>AS: Session stored
            AS-->>AC: AuthSession
            AC-->>C: 200 LoginResponse<br/>token and 5-minute inactivity notice
        end
    end

    rect rgb(248, 248, 248)
        Note over C,SS: Protected API request
        C->>S: GET or POST /api/**<br/>Authorization: Bearer token
        S->>T: Run AuthTokenFilter
        alt Missing or malformed Bearer token
            T-->>C: 401 Invalid session
        else Bearer token present
            T->>AS: authenticate(token)
            AS->>SS: refreshIfActive(token, now, 5 minutes)
            alt Session missing or inactive
                SS-->>AS: Empty session
                AS-->>T: Optional.empty()
                T-->>C: 401 Invalid session
            else Session active
                SS-->>AS: Refreshed AuthSession
                AS-->>T: AuthSession
                T->>UR: findById(userId)
                UR->>DB: SELECT user by ID
                DB-->>UR: User
                UR-->>T: Optional/User
                T->>T: Create ROLE_* authorities
                T->>S: Set SecurityContext authentication
                S->>S: Check endpoint authorization
                alt Authorized
                    S->>AC: Continue controller request
                    AC-->>C: 200 or endpoint response
                else Forbidden
                    S-->>C: 403 Forbidden
                end
            end
        end
    end

    rect rgb(255, 248, 240)
        Note over C,SS: Logout
        C->>S: POST /api/auth/logout<br/>Authorization: Bearer token
        S->>T: Authenticate bearer token
        T->>S: SecurityContext contains token and user ID
        S->>AC: logout(Authentication)
        AC->>AS: logout(token)
        AS->>SS: delete(token)
        SS-->>AS: Session removed
        AS-->>AC: Logout complete
        AC-->>C: 200 Logged out successfully
    end
```

## Numbered step summary

1. The client submits `POST /api/auth/login` with a username and password.
2. Bean validation checks `LoginRequest`.
3. `AuthController` calls `AuthService.login()`.
4. `AuthService` trims and lowercases the email-style username.
5. `UserRepository` queries SQL Server for the user.
6. `Pbkdf2PasswordHasher` verifies the password against the stored PBKDF2 hash.
7. Invalid credentials produce HTTP `401` with `Cache-Control: no-store`.
8. Valid credentials create a random UUID bearer token and `AuthSession`.
9. The session store saves the token, user ID, email, and last activity timestamp.
10. The login response returns the bearer token and the five-minute inactivity policy.
11. The client sends protected requests using `Authorization: Bearer <token>`.
12. `AuthTokenFilter` extracts the token and calls `AuthService.authenticate()`.
13. The store removes inactive sessions and refreshes active sessions.
14. The filter reloads the user and creates `ROLE_*` authorities.
15. Spring Security places authentication in `SecurityContextHolder` and applies endpoint authorization.
16. Missing, invalid, or inactive tokens produce HTTP `401`.
17. A missing role or insufficient authority produces HTTP `403`.
18. Logout deletes the bearer token from the session store.
19. Later requests using that token cannot authenticate.

## Image

[Open the authentication sequence image](authentication-sequence.svg)

![Authentication sequence](authentication-sequence.svg)

