package com.example.shop_backend.service;

import com.example.shop_backend.dto.ProductRequest;
import com.example.shop_backend.entity.Product;
import com.example.shop_backend.exception.ResourceNotFoundException;
import com.example.shop_backend.repository.ProductRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * Service quản lý các nghiệp vụ cốt lõi (CRUD) tác động lên thực thể Product.
 * Tích hợp hệ thống phân tán bao gồm Redis Caching và Kafka Event Driven.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ProductService {

    private final ProductRepository productRepository;
    private final KafkaProducerService kafkaProducerService;

    /**
     * Nghiệp vụ khởi tạo sản phẩm mới.
     * Gây hiệu ứng phụ (Side effect): Xóa Cache danh sách sản phẩm và Trigger Event đồng bộ ES.
     */
    @CacheEvict(value = "productList", allEntries = true)
    public Product createProduct(ProductRequest request) {
        log.info("Thực thi Evict Cache 'productList'. Chuẩn bị lưu bản ghi mới: {}", request.getName());
        Product product = Product.builder()
                .name(request.getName())
                .price(request.getPrice())
                .description(request.getDescription())
                .stockQuantity(request.getStockQuantity())
                .build();

        // 1. Commit Data vào Primary Database (MySQL)
        Product savedProduct = productRepository.save(product);
        // 2. Publish Message lên Broker để báo hiệu cần đồng bộ hóa
        kafkaProducerService.sendProductSyncMessage(savedProduct.getId());
        return savedProduct;
    }

    /**
     * Nghiệp vụ cập nhật thông tin sản phẩm.
     * Gây hiệu ứng phụ: Xóa mọi Cache liên quan và Trigger Event đồng bộ ES.
     */
    @CacheEvict(value = {"productList", "productDetail"}, allEntries = true)
    public Product updateProduct(Long id, ProductRequest request) {
        log.info("Thực thi Evict Cache. Xử lý yêu cầu Update cho ID: {}", id);
        Product existingProduct = productRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Thao tác thất bại: Không tìm thấy dữ liệu!"));
        existingProduct.setName(request.getName());
        existingProduct.setPrice(request.getPrice());
        existingProduct.setDescription(request.getDescription());
        existingProduct.setStockQuantity(request.getStockQuantity());

        Product savedProduct = productRepository.save(existingProduct);
        kafkaProducerService.sendProductSyncMessage(savedProduct.getId());
        return savedProduct;
    }

    /**
     * Nghiệp vụ gỡ bỏ sản phẩm khỏi hệ thống.
     */
    @CacheEvict(value = {"productList", "productDetail"}, allEntries = true)
    public void deleteProduct(Long id) {
        log.info("Thực thi Evict Cache. Xử lý yêu cầu Delete cho ID: {}", id);
        Product existingProduct = productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Thao tác thất bại: Không tìm thấy sản phẩm!"));

        // 1. Xóa khỏi Primary Database (MySQL)
        productRepository.delete(existingProduct);

        // 2. Publish Message lên Broker để báo cho Elasticsearch xóa theo
        kafkaProducerService.sendProductDeleteMessage(id);
    }

    /**
     * Truy xuất toàn bộ danh mục sản phẩm (Tích hợp Redis Cache).
     */
    @Cacheable(value = "productList")
    public List<Product> getAllProducts() {
        log.info("Cache Miss: Bypass Redis. Truy vấn trực tiếp vào Database MySQL.");
        return productRepository.findAll();
    }

    /**
     * Truy xuất chi tiết một sản phẩm dựa trên ID (Tích hợp Redis Cache).
     */
    @Cacheable(value = "productDetail", key = "#id")
    public Product getProductById(Long id) {
        log.info("Cache Miss: Bypass Redis. Truy vấn chi tiết cho ID: {}", id);
        return productRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Truy vấn thất bại: Không tìm thấy sản phẩm hợp lệ!"));
    }
}