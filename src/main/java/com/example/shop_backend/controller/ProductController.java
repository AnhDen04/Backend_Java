package com.example.shop_backend.controller;

import com.example.shop_backend.dto.ProductRequest;
import com.example.shop_backend.entity.Product;
import com.example.shop_backend.service.KafkaProducerService;
import com.example.shop_backend.service.ProductService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/products")
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;
    private final KafkaProducerService kafkaProducerService;

    // 1. Tạo sản phẩm mới (Admin)
    @PostMapping
    public ResponseEntity<Product> createProduct(@Valid @RequestBody ProductRequest request) {
        Product newProduct = productService.createProduct(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(newProduct);
    }

    // 2. Lấy toàn bộ danh sách sản phẩm
    @GetMapping
    public ResponseEntity<List<Product>> getAllProducts() {
        return ResponseEntity.ok(productService.getAllProducts());
    }

    // 3. Lấy chi tiết sản phẩm theo ID + ghi nhận lượt view qua Kafka
    @GetMapping("/{id}")
    public ResponseEntity<Product> getProductByID(@PathVariable Long id) {
        Product product = productService.getProductById(id);
        // Phát event view bất đồng bộ qua Kafka → không block response
        kafkaProducerService.sendProductViewEvent(id);
        return ResponseEntity.ok(product);
    }

    // 4. Cập nhật sản phẩm (Admin)
    @PutMapping("/{id}")
    public ResponseEntity<Product> updateProduct(
            @PathVariable Long id,
            @Valid @RequestBody ProductRequest request) {
        return ResponseEntity.ok(productService.updateProduct(id, request));
    }

    // 5. Xóa sản phẩm (Admin)
    @DeleteMapping("/{id}")
    public ResponseEntity<String> deleteProduct(@PathVariable Long id) {
        productService.deleteProduct(id);
        return ResponseEntity.ok("Đã xóa sản phẩm thành công!");
    }
}