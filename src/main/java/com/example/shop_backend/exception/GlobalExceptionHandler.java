package com.example.shop_backend.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.authorization.AuthorizationDeniedException;
import org.springframework.validation.FieldError;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;

import java.util.HashMap;
import java.util.Map;

/**
 * Lớp xử lý ngoại lệ tập trung (Global Exception Handler) cho toàn bộ hệ thống.
 * Đóng vai trò như một bộ lọc, bắt (catch) tất cả các lỗi văng ra từ Controller/Service
 * và chuẩn hóa định dạng dữ liệu trả về cho phía Client (Front-end).
 *
 * Bảng HTTP Status Code chuẩn:
 *   400 Bad Request     – Dữ liệu đầu vào sai format hoặc thiếu field
 *   401 Unauthorized    – Chưa đăng nhập hoặc sai thông tin xác thực
 *   403 Forbidden       – Đã đăng nhập nhưng không đủ quyền
 *   404 Not Found       – Không tìm thấy tài nguyên
 *   500 Internal Error  – Lỗi hệ thống không xác định
 */
@ControllerAdvice
public class GlobalExceptionHandler {

    /**
     * 400 Bad Request – Dữ liệu request không vượt qua @Valid validation.
     * VD: Giá sản phẩm âm, tên trống, thiếu email khi đăng ký.
     */
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<Map<String, String>> handleValidationException(MethodArgumentNotValidException ex) {
        Map<String, String> errors = new HashMap<>();
        for (FieldError error : ex.getBindingResult().getFieldErrors()) {
            errors.put(error.getField(), error.getDefaultMessage());
        }
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(errors);
    }

    /**
     * 401 Unauthorized – Sai username hoặc mật khẩu khi đăng nhập.
     * Spring Security ném BadCredentialsException khi authenticate thất bại.
     */
    @ExceptionHandler(BadCredentialsException.class)
    public ResponseEntity<String> handleBadCredentials(BadCredentialsException ex) {
        return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body("Sai tên đăng nhập hoặc mật khẩu!");
    }

    /**
     * 403 Forbidden – Đã đăng nhập nhưng không đủ quyền thực hiện hành động.
     * VD: USER cố tạo/sửa/xóa sản phẩm (chỉ ADMIN mới được).
     */
    @ExceptionHandler(AuthorizationDeniedException.class)
    public ResponseEntity<String> handleAuthorizationDenied(AuthorizationDeniedException ex) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body("Bạn không có quyền thực hiện hành động này!");
    }

    /**
     * 404 Not Found – Không tìm thấy tài nguyên.
     * VD: Xem/sửa/xóa sản phẩm hoặc comment không tồn tại.
     */
    @ExceptionHandler(ResourceNotFoundException.class)
    public ResponseEntity<String> handleResourceNotFound(ResourceNotFoundException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(ex.getMessage());
    }

    /**
     * 400 Bad Request – Lỗi nghiệp vụ chung.
     * VD: Username đã tồn tại, comment không thuộc về user hiện tại.
     * Đây là fallback cho các RuntimeException không được bắt cụ thể ở trên.
     */
    @ExceptionHandler(RuntimeException.class)
    public ResponseEntity<String> handleRuntimeException(RuntimeException ex) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(ex.getMessage());
    }
}