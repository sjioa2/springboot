# Authentication Sequence

## Mermaid diagram

```mermaid
sequenceDiagram
    autonumber
    actor C as Client
    participant S as Spring Security
    participant MVC as Spring MVC
    participant AC as AuthController
    participant AS as AuthService
    participant T as AuthTokenFilter
    participant EP as ApiAuthenticationEntryPoint
    participant PV as PBKDF2 verifier
    participant UR as UserRepository
    participant DB as SQL Server
    participant SS as InMemoryAuthSessionStore

    rect rgb(240, 248, 255)
        Note over C,SS: Login
        C->>MVC: POST /api/auth/login<br/>username and password
        MVC->>MVC: Bind and validate @Valid LoginRequest<br/>username ≤320; password ≤128; both nonblank
        alt Invalid request
            MVC-->>C: 400 Bad Request
        else Valid request
            MVC->>AC: Invoke login(valid request)
            AC->>AS: login(username, password)
            AS->>AS: Trim and lowercase email
            AS->>UR: findByEmail(normalizedEmail)
            UR->>DB: SELECT user by email
            DB-->>UR: User or empty result
            UR-->>AS: Optional<User>
            AS->>PV: matches(rawPassword, stored hash or null)
            Note over PV: Unknown email uses a dummy PBKDF2 hash check
            PV-->>AS: Password result
            alt Invalid credentials
                AS-->>AC: Throw InvalidCredentialsException
                AC-->>MVC: 401 Unauthorized + no-store
                MVC-->>C: Generic authentication error
            else Valid credentials
                AS->>AS: Create UUID token and AuthSession
                AS->>SS: save(session)
                SS-->>AS: Session stored
                AS-->>AC: AuthSession
                AC-->>MVC: 200 LoginResponse<br/>token and 5-minute inactivity notice; no-store
                MVC-->>C: Login response
            end
        end
    end

    rect rgb(248, 248, 248)
        Note over C,SS: Protected API request
        C->>S: GET or POST /api/**<br/>Authorization: Bearer token
        S->>T: Run filter (except login)
        alt Missing or non-Bearer header
            T->>S: Continue without authentication
            S->>EP: Protected endpoint requires authentication
            EP-->>C: 401 Unauthorized + no-store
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
                alt User no longer exists
                    T->>AS: logout(token)
                    AS->>SS: delete(token)
                    T-->>C: 401 Unauthorized
                else User exists
                    alt User must change password and path is not an allowed exception
                        Note over T: Only GET /api/auth/me, POST /api/auth/change-password,<br/>and POST /api/auth/logout are allowed
                        T-->>C: 403 Password change required
                    else Password-change gate passed
                        T->>T: Map all roles to ROLE_* authorities
                        T->>S: Set SecurityContext authentication
                        S->>S: Check endpoint authorization
                        alt Authorized
                            S->>AC: Continue controller request
                            AC-->>C: Endpoint response
                        else Forbidden
                            S-->>C: 403 Forbidden
                        end
                    end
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

1. The client submits `POST /api/auth/login` with an email in `username` and a password.
2. Spring MVC binds and validates the request: both fields must be nonblank; username is at most 320 characters and password at most 128.
3. `AuthController` calls `AuthService.login()`, which trims and lowercases the email before looking it up in SQL Server.
4. The PBKDF2 verifier checks the supplied password. For an unknown email, it checks against a dummy hash to reduce timing differences.
5. Unknown email or incorrect password returns HTTP `401` with `Cache-Control: no-store`.
6. Valid credentials create a random UUID bearer token and an `AuthSession`.
7. The in-memory session store saves the token, user ID, email, and last-activity time.
8. The login response returns the token and the five-minute inactivity policy with `Cache-Control: no-store`.
9. The client sends a protected request with `Authorization: Bearer <token>`.
10. `AuthTokenFilter` runs for `/api/**` requests except login. A missing or non-Bearer header continues unauthenticated through the filter chain.
11. A protected endpoint without authentication receives `401` from `ApiAuthenticationEntryPoint`; an empty, unknown, or expired Bearer token receives `401` from the filter.
12. `AuthService.authenticate()` asks the store to expire inactive sessions or refresh the last-activity timestamp for an active session.
13. The filter reloads the user. If the user was deleted, the token is removed and the request receives `401`.
14. If `mustChangePassword` is true, only `GET /api/auth/me`, `POST /api/auth/change-password`, and `POST /api/auth/logout` pass the filter's password-change gate; other API requests receive `403`.
15. The filter maps every assigned role (`SUPER_ADMIN`, `ADMIN`, `DEVELOPER`, `END_USER`) to a `ROLE_*` authority and sets the authentication in `SecurityContextHolder`.
16. Spring Security checks endpoint authorization. Insufficient authority returns `403`; otherwise the request reaches its controller.
17. The endpoint returns its response to the client.
18. Logout is a protected request; the controller reads the authenticated bearer token and asks `AuthService` to delete it from the store.
19. The client receives the logout response with `Cache-Control: no-store`.
20. Later use of the deleted token cannot authenticate and returns `401` on protected endpoints.

## Image

[Open the authentication sequence image](authentication-sequence.svg)

![Authentication sequence](authentication-sequence.svg)

