package vn.edu.it3120.registration.api.dto;

public record AuthResponse(
        String token,
        UserInfoDTO user
) {
}
