package com.example.shop_backend.exception;

/**
 * Exception dùng khi không tìm thấy tài nguyên trong DB.
 * Ném exception này trong Service → GlobalExceptionHandler bắt → trả về 404.
 *
 * Cách dùng trong Service:
 *   Product product = productRepository.findById(id)
 *       .orElseThrow(() -> new ResourceNotFoundException("Không tìm thấy sản phẩm ID: " + id));
 */
public class ResourceNotFoundException extends RuntimeException {
    public ResourceNotFoundException(String message) {
        super(message);
    }
}