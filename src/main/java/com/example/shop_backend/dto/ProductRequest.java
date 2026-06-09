package com.example.shop_backend.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;
import lombok.AllArgsConstructor;
import lombok.NoArgsConstructor;

/**
 * DTO tiếp nhận payload cho nghiệp vụ tạo mới hoặc cập nhật thông tin sản phẩm.
 * Ràng buộc các quy tắc kiểm duyệt nghiêm ngặt về giá cả và số lượng tồn kho.
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
public class ProductRequest {

    // Tên gọi định danh của sản phẩm
    @NotBlank(message = "Tên sản phẩm không được để trống!")
    private String name;

    // Đơn giá sản phẩm
    @NotNull(message = "Giá sản phẩm không được để trống!")
    @Min(value = 0, message = "Giá sản phẩm phải lớn hơn hoặc bằng 0!")
    private Double price;

    // Mô tả chi tiết các đặc tính hoặc thông số của sản phẩm
    private String description;

    // Tổng số lượng hàng hóa còn tồn trong kho
    @NotNull(message = "Số lượng kho không được để trống!")
    @Min(value = 0, message = "Số lượng trong kho không được là số âm!")
    private Integer stockQuantity;
}