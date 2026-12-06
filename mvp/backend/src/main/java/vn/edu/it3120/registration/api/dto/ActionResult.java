package vn.edu.it3120.registration.api.dto;

public record ActionResult<T>(
        boolean success,
        String code,
        String message,
        T data
) {
    public static <T> ActionResult<T> ok(String message, T data) {
        return new ActionResult<>(true, "SUCCESS", message, data);
    }

    public static <T> ActionResult<T> fail(String code, String message) {
        return new ActionResult<>(false, code, message, null);
    }
}
