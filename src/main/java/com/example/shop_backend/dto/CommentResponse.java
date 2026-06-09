package com.example.shop_backend.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO đóng gói dữ liệu phản hồi cho danh sách hoặc chi tiết bình luận.
 * Lớp này giúp che giấu Entity (Comment) thật, tuyệt đối không làm lộ các thông tin nhạy cảm của User (như email, mật khẩu).
 */
@Data
@Builder
@AllArgsConstructor
@NoArgsConstructor
public class CommentResponse {

    // Định danh duy nhất của bình luận trong hệ thống
    private Long id;
    // Nội dung hiển thị của bình luận
    private String content;
    // Tên hiển thị của tác giả (Lược bỏ hoàn toàn Entity User để bảo mật)
    private String authorName;
    // Định danh của sản phẩm chứa bình luận
    private Long productId;
}