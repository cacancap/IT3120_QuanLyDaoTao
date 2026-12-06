package vn.edu.it3120.registration.domain.model;

public record UserAuthRecord(
        String userId,
        String fullName,
        String email,
        String passwordHash,
        String role,
        String major,
        String cohort,
        String department
) {
}
