package backend.exception;
import backend.dto.response.ApiResponse;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

    @ExceptionHandler(InvalidCredentialsException.class)
    public ResponseEntity<ApiResponse<?>> handleInvalidCredentials(InvalidCredentialsException ex) {
        ApiResponse<?> response = new ApiResponse<>(false, ex.getMessage());
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(response);
    }
    
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<ApiResponse<?>> handleResourceNotFound(ResourceNotFoundException ex) {
        ApiResponse<?> response = new ApiResponse<>(false, ex.getMessage());
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<ApiResponse<?>> handleAccessDenied(AccessDeniedException ex) {
        ApiResponse<?> response = new ApiResponse<>(false, ex.getMessage());
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(response);
    }

    @ExceptionHandler(DataIntegrityViolationException.class)
    public ResponseEntity<ApiResponse<?>> handleDataIntegrityViolation(DataIntegrityViolationException ex) {
        String rootMsg = ex.getMostSpecificCause() != null ? ex.getMostSpecificCause().getMessage() : "";
        String lower = rootMsg != null ? rootMsg.toLowerCase() : "";
        String friendlyMsg = "Thông tin nhập vào bị trùng lặp hoặc không hợp lệ";
        if (lower.contains("duplicate entry")) {
            if (lower.contains("phone") || lower.contains("uk_du5v5sr43g5bfnji4vb8hg5s3")) {
                friendlyMsg = "Số điện thoại này đã được đăng ký";
            } else if (lower.contains("email") || lower.contains("uk_6dotkott2kjsp8vw4d0m25fb7")) {
                friendlyMsg = "Email này đã được đăng ký";
            } else {
                friendlyMsg = "Dữ liệu đã tồn tại trong hệ thống";
            }
        }
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new ApiResponse<>(false, friendlyMsg));
    }
    
    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<ApiResponse<?>> handleRuntimeException(RuntimeException ex) {
        String msg = ex.getMessage();
        if (msg == null || msg.isBlank() || looksTechnical(msg)) {
            msg = "Không thể xử lý yêu cầu, vui lòng kiểm tra lại thông tin";
        }
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new ApiResponse<>(false, msg));
    }
    
    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiResponse<?>> handleGenericException(Exception ex) {
        ApiResponse<?> response = new ApiResponse<>(false, "Hệ thống đang bận, vui lòng thử lại sau");
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR).body(response);
    }

    private boolean looksTechnical(String msg) {
        String lower = msg.toLowerCase();
        return lower.contains("could not execute")
                || lower.contains("sql")
                || lower.contains("jdbc")
                || lower.contains("hibernate")
                || lower.contains("duplicate entry")
                || lower.contains("constraint");
    }
}
