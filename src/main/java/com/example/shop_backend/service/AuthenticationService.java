package com.example.shop_backend.service;

import com.example.shop_backend.dto.AuthResponse;
import com.example.shop_backend.dto.LoginRequest;
import com.example.shop_backend.dto.RegisterRequest;
import com.example.shop_backend.entity.Role;
import com.example.shop_backend.entity.User;
import com.example.shop_backend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

/**
 * Service quản lý các nghiệp vụ cốt lõi liên quan đến xác thực và định danh người dùng (IAM).
 */
@Service
@RequiredArgsConstructor
public class AuthenticationService {

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtService jwtService;

    /**
     * Nghiệp vụ đăng ký tài khoản mới.
     * Xử lý mã hóa mật khẩu và cấp phát token ngay sau khi khởi tạo thành công.
     */
    public AuthResponse register(RegisterRequest request) {
        // Kiểm tra tính duy nhất của Username để ngăn chặn trùng lặp dữ liệu (Data Integrity)
        if (userRepository.findByUsername(request.getUsername()).isPresent()) {
            throw new RuntimeException("Lỗi: Tên đăng nhập này đã tồn tại trong hệ thống!");
        }

        User user = User.builder()
                .username(request.getUsername())
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword())) // Băm mật khẩu bằng BCrypt
                .role(Role.USER) // Gán quyền mặc định cho tài khoản mới
                .build();

        userRepository.save(user);
        // Khởi tạo JWT Token và trả về ngay để client lưu trữ phiên làm việc
        String token = jwtService.generateToken(user.getUsername());
        return new AuthResponse(token);
    }
    /**
     * Nghiệp vụ đăng nhập và cấp phát phiên làm việc (Session Stateless) qua JWT.
     */
    public AuthResponse login(LoginRequest request) {
        // Truy vấn thông tin người dùng từ cơ sở dữ liệu
        User user = userRepository.findByUsername(request.getUsername())
                .orElseThrow(() -> new RuntimeException("Tài khoản không tồn tại!"));
        // Đối chiếu mật khẩu bản rõ (Plaintext) với mã băm (Hash) lưu trong DB
        if (!passwordEncoder.matches(request.getPassword(), user.getPassword())) {
            throw new RuntimeException("Sai thông tin đăng nhập!");
        }
        String token = jwtService.generateToken(user.getUsername());
           return new AuthResponse(token);
    }
}