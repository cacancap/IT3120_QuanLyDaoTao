package vn.edu.it3120.registration.infrastructure.security;

public record AuthenticatedUser(
        String userId,
        String role,
        String fullName
) {
}
