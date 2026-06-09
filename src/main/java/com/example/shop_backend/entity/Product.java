package com.example.shop_backend.entity;

import jakarta.persistence.*;
import lombok.*;
import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import java.io.Serializable;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import java.time.LocalDateTime;
import com.fasterxml.jackson.databind.annotation.JsonDeserialize;
import com.fasterxml.jackson.databind.annotation.JsonSerialize;
import com.fasterxml.jackson.datatype.jsr310.deser.LocalDateTimeDeserializer;
import com.fasterxml.jackson.datatype.jsr310.ser.LocalDateTimeSerializer;

/**
 * Entity đại diện cho bảng 'products'.
 * Quản lý thông tin danh mục hàng hóa và tích hợp tuần tự hóa JSON phục vụ cơ chế Caching qua Redis.
 */
@Entity
@Table(name = "products")
@Getter @Setter @NoArgsConstructor @AllArgsConstructor @Builder
@JsonIgnoreProperties({"hibernateLazyInitializer", "handler"})
public class Product implements Serializable {

    // Khóa chính tự tăng của sản phẩm
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Tên sản phẩm
    @Column(nullable = false, length = 100)
    private String name;

    // Đơn giá hiển thị của sản phẩm
    @Column(nullable = false)
    private Double price;

    // Mô tả chi tiết thông số hoặc đặc tính sản phẩm
    @Column(length = 500)
    private String description;

    // Số lượng hàng hóa thực tế còn tồn trong kho
    @Column(nullable = false)
    private Integer stockQuantity;

    // Tích hợp Serializer/Deserializer của Jackson để tránh lỗi định dạng chuỗi thời gian khi đẩy vào Redis Cache
    @JsonSerialize(using = LocalDateTimeSerializer.class)
    @JsonDeserialize(using = LocalDateTimeDeserializer.class)
    @CreationTimestamp
    @Column(updatable = false)
    private LocalDateTime createdAt;

    // Thời điểm cập nhật thông tin sản phẩm lần cuối
    @JsonSerialize(using = LocalDateTimeSerializer.class)
    @JsonDeserialize(using = LocalDateTimeDeserializer.class)
    @UpdateTimestamp
    private LocalDateTime updatedAt;

    // Tổng số lượt truy cập/xem chi tiết của sản phẩm
    @Column(name = "view_count")
    private Integer viewCount = 0;
}