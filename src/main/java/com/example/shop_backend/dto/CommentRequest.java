package com.example.shop_backend.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO tiếp nhận payload từ client khi có yêu cầu tạo mới hoặc cập nhật bình luận.
 * Tích hợp sẵn các annotation validation cơ bản để đảm bảo tính toàn vẹn dữ liệu đầu vào.
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CommentRequest {

    // Định danh (ID) của sản phẩm mà bình luận này hướng tới
    @NotNull(message = "ID sản phẩm không được để trống!")
    private Long productId;

    // Nội dung văn bản chi tiết của bình luận
    @NotBlank(message = "Nội dung bình luận không được để trống!")
    private String content;

}