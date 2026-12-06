package vn.edu.it3120.registration.domain.exception;

public class InvalidScheduleFormatException extends RuntimeException {

    public InvalidScheduleFormatException(String message) {
        super(message);
    }

    public InvalidScheduleFormatException(String message, Throwable cause) {
        super(message, cause);
    }
}
