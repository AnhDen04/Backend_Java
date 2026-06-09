package com.example.shop_backend.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import java.time.LocalDateTime;

/**
 * Entity đại diện cho bảng 'comments' trong cơ sở dữ liệu.
 * Quản lý dữ liệu lưu trữ các đánh giá, nhận xét của người dùng đối với sản phẩm.
 */
@Entity
@Table(name = "comments")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
public class Comment {

    // Khóa chính tự tăng của bản ghi bình luận
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Nội dung chi tiết của bình luận
    @Column(nullable = false, columnDefinition = "TEXT")
    private String content;

    // Quan hệ N-1 với User: Nhiều bình luận thuộc về một người dùng
    @ManyToOne
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    // Quan hệ N-1 với Product: Nhiều bình luận thuộc về một sản phẩm
    @ManyToOne
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    // Thời điểm tạo bản ghi (Hibernate tự gán khi insert, không cho phép update)
    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime createdAt;

    // Thời điểm cập nhật gần nhất (Hibernate tự cập nhật khi update)
    @UpdateTimestamp
    private LocalDateTime updatedAt;
}
