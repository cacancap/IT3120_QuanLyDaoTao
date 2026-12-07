package vn.edu.it3120.registration.api.advice;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.http.converter.HttpMessageNotReadableException;
import org.springframework.validation.FieldError;
import org.springframework.web.HttpRequestMethodNotSupportedException;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.MissingServletRequestParameterException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import vn.edu.it3120.registration.api.dto.ActionResult;
import vn.edu.it3120.registration.domain.exception.BusinessRuleException;
import vn.edu.it3120.registration.domain.exception.InvalidScheduleFormatException;

@RestControllerAdvice
public class GlobalExceptionHandler {

    private static final Logger log = LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(BusinessRuleException.class)
    public ResponseEntity<ActionResult<Void>> handleBusinessRule(BusinessRuleException ex) {
        return ResponseEntity.status(ex.getHttpStatus())
                .body(ActionResult.fail(ex.getErrorCode(), ex.getMessage()));
    }

    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ActionResult<Void>> handleValidation(MethodArgumentNotValidException ex) {
        FieldError firstError = ex.getBindingResult().getFieldErrors().stream().findFirst().orElse(null);
        String msg = firstError != null && firstError.getDefaultMessage() != null
                ? firstError.getDefaultMessage()
                : "Dữ liệu đầu vào không hợp lệ.";
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(ActionResult.fail("ERR_VALIDATION", msg));
    }

    @ExceptionHandler(MissingServletRequestParameterException.class)
    public ResponseEntity<ActionResult<Void>> handleMissingParam(MissingServletRequestParameterException ex) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(ActionResult.fail("ERR_VALIDATION", "Thiếu tham số bắt buộc: " + ex.getParameterName()));
    }

    @ExceptionHandler(HttpMessageNotReadableException.class)
    public ResponseEntity<ActionResult<Void>> handleUnreadableBody(HttpMessageNotReadableException ex) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                .body(ActionResult.fail("ERR_VALIDATION", "Nội dung JSON gửi lên không hợp lệ."));
    }

    @ExceptionHandler(HttpRequestMethodNotSupportedException.class)
    public ResponseEntity<ActionResult<Void>> handleMethodNotSupported(HttpRequestMethodNotSupportedException ex) {
        return ResponseEntity.status(HttpStatus.METHOD_NOT_ALLOWED)
                .body(ActionResult.fail("ERR_VALIDATION", "Phương thức HTTP không được hỗ trợ: " + ex.getMethod()));
    }

    @ExceptionHandler(InvalidScheduleFormatException.class)
    public ResponseEntity<ActionResult<Void>> handleInvalidSchedule(InvalidScheduleFormatException ex) {
        log.error("Invalid schedule format in database", ex);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ActionResult.fail("ERR_SYSTEM", ex.getMessage()));
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ActionResult<Void>> handleGeneric(Exception ex) {
        log.error("Unhandled exception in REST API", ex);
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(ActionResult.fail("ERR_SYSTEM", "Lỗi hệ thống nội bộ, vui lòng thử lại sau."));
    }
}
