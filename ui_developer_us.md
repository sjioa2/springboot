# UI Developer User Story: Authentication and Inactivity Logout

## User story

**As a** registered user,  
**I want** to sign in, sign out, and be returned to sign-in when my session expires,  
**so that** my account and task data are protected when I leave the application unattended.

## Scope

Implement the authentication experience in the frontend application. This repository currently contains the Spring Boot API but no frontend project, so this document is the UI implementation handoff.

## API contract

### Sign in

`POST /api/auth/login` is public. Send JSON:

```json
{
  "username": "developer@example.com",
  "password": "your-password"
}
```

Although the field is named `username`, the current backend only supports email addresses. A successful response (`200 OK`) is:

```json
{
  "token": "<bearer-token>",
  "expiresAfterInactivity": "5 minutes"
}
```

Invalid credentials return `401 Unauthorized`:

```json
{
  "error": "Invalid username/email or password"
}
```

### Authenticated requests and sign out

Every `/api/**` request other than login requires:

```http
Authorization: Bearer <token>
```

Each accepted authenticated API request refreshes the server-side five-minute inactivity window. Sign out with `POST /api/auth/logout` and the same header; success is `200 OK` with:

```json
{
  "message": "Logged out successfully"
}
```

Missing, invalid, logged-out, or expired tokens return `401 Unauthorized`:

```json
{
  "error": "Session expired due to inactivity or invalid token"
}
```

## UI implementation tasks

- Add a sign-in screen with accessible email and password fields, client-side required-field validation, submit/loading states, and clear error feedback.
- On successful sign-in, retain the token for the active UI session and configure the shared API client to attach it to every protected request. Never put the token in a URL, console log, analytics event, or error report.
- Prefer in-memory token storage. The API returns a bearer token and does not currently provide an HttpOnly cookie; do not persist the token in `localStorage`. If surviving a page refresh is required, agree on an approved storage/session design before implementing it.
- Restrict authenticated screens/routes when no token is available. Do not treat client-side route protection as a substitute for backend authorization.
- Add a sign-out control that calls the logout endpoint, clears local authentication and user state, and navigates to sign-in. Clear local state even if the request fails or the server reports that the session has already expired.
- Handle `401` responses from any protected request centrally: clear the token and authenticated state, redirect to sign-in, and show a useful session-expired message. Avoid repeated redirects or duplicate notifications when several requests fail together.
- Optionally show an inactivity warning/countdown. Treat the server as authoritative: UI activity that does not result in an authenticated API request does **not** refresh the server timeout. Do not claim the session is extended solely because the user moved a mouse or typed.
- Ensure sign-in and session-expiry states work with keyboard and screen-reader navigation and on supported mobile/desktop layouts.

## Acceptance criteria

1. Submitting valid credentials stores the returned token for the active UI session and opens the authenticated area.
2. Invalid credentials leave the user signed out and display the API error in a user-friendly way.
3. Every protected API request includes the bearer token; login does not require one.
4. Successful authenticated API calls keep the backend session active by using the same token.
5. Manual sign-out calls the logout endpoint, clears local session data, and returns to sign-in.
6. A `401` from a protected endpoint clears local session data and returns the user to sign-in with an appropriate message.
7. If an inactivity warning is implemented, it does not imply that local UI activity alone extends the backend session.

## Suggested UI tests

- Successful login and invalid-credential responses.
- Shared API client attaches the bearer token only to protected API requests.
- Manual logout clears state and navigates to sign-in, including when the token has already expired.
- A protected-request `401` clears state and redirects once, even when multiple requests fail together.
- Route guards and sign-in form accessibility/validation.

## Backend constraints to account for

- The current user record has an email but no separate username; use email in the login field.
- The backend session store is in process memory. Sessions are lost on restart and are not shared across multiple API instances.
- There is no public registration flow. A user account must already exist before sign-in.
- User account status values have no defined enabled/disabled semantics yet; the UI should not infer account eligibility from them.
