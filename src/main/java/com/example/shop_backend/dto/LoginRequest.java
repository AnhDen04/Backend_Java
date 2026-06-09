package com.example.shop_backend.dto;

import lombok.Data;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;

/**
 * DTO tiếp nhận payload chứa thông tin đăng nhập từ phía client.
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class LoginRequest {

    // Tên tài khoản do người dùng cung cấp
    @NotBlank(message = "Tên đăng nhập không được để trống!")
    private String username;
    // Mật khẩu dạng bản rõ truyền từ client
    @NotBlank(message = "Mật khẩu không được để trống!")
    private String password;
}