package com.example.shop_backend.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO (Data Transfer Object) chịu trách nhiệm đóng gói dữ liệu phản hồi
 * sau khi người dùng xác thực (đăng nhập/đăng ký) thành công.
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class AuthResponse {

    // Chuỗi mã thông báo JWT được cấp phát để client sử dụng cho các request bảo mật tiếp theo
    private String token;
}