package com.example.shop_backend.entity;

import jakarta.persistence.*;
import lombok.*;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collection;
import java.util.List;

/**
 * Entity đại diện cho bảng 'users'.
 * Quản lý thông tin tài khoản đăng nhập và triển khai trực tiếp interface UserDetails của Spring Security.
 */
@Entity
@Table(name = "users")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class User implements UserDetails {

    // Khóa chính tự tăng của tài khoản
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Tên định danh đăng nhập (Đảm bảo tính duy nhất trên toàn hệ thống)
    @Column(nullable = false, unique = true, length = 50)
    private String username;

    // Mật khẩu đã được mã hóa một chiều (BCrypt Hashing)
    @Column(nullable = false)
    private String password;

    // Địa chỉ thư điện tử của người dùng (Đảm bảo tính duy nhất)
    @Column(nullable = false, unique = true, length = 100)
    private String email;

    // Phân quyền hiện tại của tài khoản (USER hoặc ADMIN)
    @Enumerated(EnumType.STRING)
    private Role role;

    /**
     * Fix: Lombok @Getter tạo getUsername() từ field username,
     * nhưng Java yêu cầu @Override rõ ràng khi implement UserDetails.
     * Thêm @Override để compiler nhận ra đây là implementation của interface.
     */
    @Override
    public String getUsername() {
        return username;
    }

    /**
     * Fix: Tương tự getPassword() cần @Override rõ ràng.
     */
    @Override
    public String getPassword() {
        return password;
    }

    /**
     * Cấp phát quyền hạn (Authorities) cho Spring Security.
     * Tiền tố "ROLE_" được tự động thêm vào để tuân thủ chuẩn naming convention của framework.
     */
    @Override
    public Collection<? extends GrantedAuthority> getAuthorities() {
        return List.of(new SimpleGrantedAuthority("ROLE_" + role.name()));
    }

    // Trạng thái tài khoản: Không bị hết hạn
    @Override
    public boolean isAccountNonExpired() { return true; }

    // Trạng thái tài khoản: Không bị khóa tạm thời
    @Override
    public boolean isAccountNonLocked() { return true; }

    // Trạng thái thông tin xác thực (Mật khẩu): Không bị hết hạn.
    @Override
    public boolean isCredentialsNonExpired() { return true; }

    // Trạng thái hoạt động: Tài khoản đang được kích hoạt
    @Override
    public boolean isEnabled() { return true; }
}