package com.example.shop_backend.controller;

import com.example.shop_backend.dto.CommentRequest;
import com.example.shop_backend.dto.CommentResponse;
import com.example.shop_backend.service.CommentService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/comments") // Endpoint gốc quản lý các thao tác với tài nguyên Bình luận (Comments)
@RequiredArgsConstructor
public class CommentController {

    private final CommentService commentService;
    // 1. Endpoint truy xuất danh sách bình luận theo ID sản phẩm (Truy cập công khai - Public)
    @GetMapping("/product/{productId}")
    public ResponseEntity<List<CommentResponse>> getCommentsByProduct(@PathVariable Long productId) {
        return ResponseEntity.ok(commentService.getCommentsByProduct(productId));
    }
    // 2. Endpoint tạo mới bình luận (Yêu cầu xác thực JWT - Authenticated)
    @PostMapping
    public ResponseEntity<CommentResponse> createComment(@Valid @RequestBody CommentRequest request) {
        return ResponseEntity.ok(commentService.createComment(request));
    }
    // 3. Endpoint cập nhật nội dung bình luận đã tồn tại
    @PutMapping("/{id}")
    public ResponseEntity<CommentResponse> updateComment(
            @PathVariable Long id,
            @Valid @RequestBody CommentRequest request) {
        return ResponseEntity.ok(commentService.updateComment(id, request));
    }
    // 4. Endpoint xóa bình luận khỏi hệ thống
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteComment(@PathVariable Long id) {
        commentService.deleteComment(id);
        return ResponseEntity.ok("Đã xóa bình luận thành công!");
    }
}