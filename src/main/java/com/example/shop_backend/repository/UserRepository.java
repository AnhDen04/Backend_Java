package com.example.shop_backend.repository;

import com.example.shop_backend.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

/**
 * Interface quản lý kho dữ liệu tài khoản người dùng.
 * Phục vụ Spring Security và các nghiệp vụ xác thực.
 */
@Repository
public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByUsername(String username);

    Boolean existsByUsername(String username);
}