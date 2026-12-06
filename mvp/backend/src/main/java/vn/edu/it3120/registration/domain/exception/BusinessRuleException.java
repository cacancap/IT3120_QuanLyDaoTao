package vn.edu.it3120.registration.domain.exception;

public class BusinessRuleException extends RuntimeException {

    private final String errorCode;
    private final int httpStatus;

    public BusinessRuleException(String errorCode, int httpStatus, String message) {
        super(message);
        this.errorCode = errorCode;
        this.httpStatus = httpStatus;
    }

    public String getErrorCode() {
        return errorCode;
    }

    public int getHttpStatus() {
        return httpStatus;
    }
}
