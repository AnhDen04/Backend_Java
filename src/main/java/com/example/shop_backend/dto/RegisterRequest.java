package com.example.shop_backend.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO tiếp nhận payload cho nghiệp vụ khởi tạo tài khoản thành viên mới.
 * Ràng buộc chặt chẽ các định dạng về độ dài mật khẩu và cấu trúc email chuẩn quốc tế.
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class RegisterRequest {

    // Tên định danh tài khoản dùng để đăng nhập hệ thống
    @NotBlank(message = "Tên đăng nhập không được để trống!")
    private String username;

    // Mật khẩu thiết lập ban đầuư
    @NotBlank(message = "Mật khẩu không được để trống! ")
    @Size(min = 6, message = "Mật khẩu ít nhất phải có 6 kí tự!")
    private String password;

    // Địa chỉ thư điện tử dùng để liên lạc, nhận thông báo hoặc khôi phục tài khoản
    @NotBlank(message = "Email không được để trống! ")
    @Email(message = "Email không đúng định dạng!")
    private String email;
}