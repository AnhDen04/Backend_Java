package com.example.shop_backend.service;

import com.example.shop_backend.dto.CommentRequest;
import com.example.shop_backend.dto.CommentResponse;
import com.example.shop_backend.entity.Comment;
import com.example.shop_backend.entity.Product;
import com.example.shop_backend.entity.User;
import com.example.shop_backend.exception.ResourceNotFoundException;
import com.example.shop_backend.repository.CommentRepository;
import com.example.shop_backend.repository.ProductRepository;
import com.example.shop_backend.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Service xử lý các luồng nghiệp vụ tương tác với bình luận (Đọc, Thêm, Sửa, Xóa).
 */
@Service
@RequiredArgsConstructor
public class CommentService {

    private final CommentRepository commentRepository;
    private final ProductRepository productRepository;
    private final UserRepository userRepository;

    /**
     * Hàm nội bộ (Helper Method) để trích xuất thông tin người dùng hiện tại
     * từ Security Context (dựa trên JWT Token của request).
     */
    private User getCurrentUser() {
        String username = SecurityContextHolder.getContext().getAuthentication().getName();
        return userRepository.findByUsername(username)
                // FIX: dùng ResourceNotFoundException → GlobalExceptionHandler trả 404
                .orElseThrow(() -> new ResourceNotFoundException("Không xác định được danh tính người dùng!"));
    }

    // 1. NGHIỆP VỤ TẠO BÌNH LUẬN MỚI
    public CommentResponse createComment(CommentRequest request) {
        User currentUser = getCurrentUser();
        Product product = productRepository.findById(request.getProductId())
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy sản phẩm yêu cầu!"));
        Comment comment = Comment.builder()
                .content(request.getContent())
                .user(currentUser)
                .product(product)
                .build();
        Comment savedComment = commentRepository.save(comment);
        return mapToResponse(savedComment);
    }

    // 2. NGHIỆP VỤ TRUY XUẤT DANH SÁCH BÌNH LUẬN
    public List<CommentResponse> getCommentsByProduct(Long productId) {
        List<Comment> comments = commentRepository.findByProductId(productId);
        return comments.stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    /**
     * Hàm chuyển đổi (Mapper) từ Entity Comment sang CommentResponse DTO.
     */
    private CommentResponse mapToResponse(Comment comment) {
        return CommentResponse.builder()
                .id(comment.getId())
                .content(comment.getContent())
                .authorName(comment.getUser().getUsername())
                .productId(comment.getProduct().getId())
                .build();
    }

    // 3. NGHIỆP VỤ CẬP NHẬT BÌNH LUẬN
    public CommentResponse updateComment(Long commentId, CommentRequest request) {
        User currentUser = getCurrentUser();
        Comment existingComment = commentRepository.findById(commentId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy bình luận ID: " + commentId));
        // FIX: ném RuntimeException → GlobalExceptionHandler trả 400
        // (Đây là lỗi nghiệp vụ, không phải 404 nên dùng RuntimeException là đúng)
        if (!existingComment.getUser().getId().equals(currentUser.getId())) {
            throw new RuntimeException("Access Denied: Không có quyền chỉnh sửa bình luận của người khác!");
        }
        existingComment.setContent(request.getContent());
        Comment updatedComment = commentRepository.save(existingComment);
        return mapToResponse(updatedComment);
    }

    // 4. NGHIỆP VỤ XÓA BÌNH LUẬN
    public void deleteComment(Long commentId) {
        User currentUser = getCurrentUser();
        Comment existingComment = commentRepository.findById(commentId)
                .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy bình luận ID: " + commentId));
        boolean isAuthor = existingComment.getUser().getId().equals(currentUser.getId());
        boolean isAdmin = currentUser.getRole().name().equals("ADMIN");
        if (!isAuthor && !isAdmin) {
            throw new RuntimeException("Access Denied: Không có quyền xóa bình luận này!");
        }
        commentRepository.delete(existingComment);
    }
}