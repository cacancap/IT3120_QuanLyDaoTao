package vn.edu.it3120.registration.domain.model;

public record ValidationResult(
        boolean valid,
        String errorCode,
        String message
) {
    public static ValidationResult ok() {
        return new ValidationResult(true, "OK", "Hợp lệ mọi quy chế học vụ");
    }

    public static ValidationResult fail(String errorCode, String message) {
        return new ValidationResult(false, errorCode, message);
    }
}
