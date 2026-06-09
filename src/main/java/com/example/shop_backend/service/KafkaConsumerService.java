package com.example.shop_backend.service;

import com.example.shop_backend.document.ProductDocument;
import com.example.shop_backend.entity.Product;
import com.example.shop_backend.repository.ProductRepository;
import com.example.shop_backend.repository.ProductSearchRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Slf4j
@Service
@RequiredArgsConstructor
public class KafkaConsumerService {

    private final ProductRepository productRepository;
    private final ProductSearchRepository productSearchRepository;
    private final ObjectMapper objectMapper;

    /**
     * Lắng nghe topic product-view-topic.
     * Parse JSON → lấy productId → cộng dồn viewCount vào DB.
     */
    @KafkaListener(topics = "product-view-topic", groupId = "shop-backend-group")
    @Transactional
    public void listenProductView(String message) {
        log.info("[KAFKA CONSUMER] Nhận event VIEW_PRODUCT: {}", message);
        try {
            // Parse JSON: {"productId": 1, "action": "VIEW"}
            JsonNode json = objectMapper.readTree(message);
            Long productId = json.get("productId").asLong();

            productRepository.findById(productId).ifPresentOrElse(
                    product -> {
                        int currentView = product.getViewCount() == null ? 0 : product.getViewCount();
                        product.setViewCount(currentView + 1);
                        productRepository.save(product);
                        log.info("[VIEW COUNT] Sản phẩm ID={} | viewCount={}", productId, product.getViewCount());
                    },
                    () -> log.warn("[KAFKA CONSUMER] Không tìm thấy sản phẩm ID={}", productId)
            );
        } catch (Exception e) {
            log.error("[KAFKA CONSUMER] Lỗi xử lý view event: {}", e.getMessage());
        }
    }

    /**
     * Lắng nghe topic product-sync-topic.
     * Đồng bộ (upsert) sản phẩm từ MySQL vào Elasticsearch.
     */
    @KafkaListener(topics = "product-sync-topic", groupId = "shop-backend-group")
    public void listenProductSync(String productIdStr) {
        log.info("[KAFKA CONSUMER] Đồng bộ ES cho Product ID: {}", productIdStr);
        try {
            Long productId = Long.parseLong(productIdStr.trim());
            Product product = productRepository.findById(productId)
                    .orElseThrow(() -> new RuntimeException("Không tìm thấy sản phẩm ID: " + productId));

            ProductDocument document = ProductDocument.builder()
                    .id(String.valueOf(product.getId()))
                    .name(product.getName())
                    .price(product.getPrice())
                    .description(product.getDescription())
                    .build();

            productSearchRepository.save(document);
            log.info("[ES] Index thành công: {}", document.getName());
        } catch (Exception e) {
            log.error("[KAFKA CONSUMER] Lỗi sync ES: {}", e.getMessage());
        }
    }

    /**
     * Lắng nghe topic product-delete-topic.
     * Xóa document khỏi Elasticsearch khi sản phẩm bị xóa khỏi DB.
     * Thiếu consumer này → sản phẩm đã xóa vẫn xuất hiện trong kết quả search.
     */
    @KafkaListener(topics = "product-delete-topic", groupId = "shop-backend-group")
    public void listenProductDelete(String productIdStr) {
        log.info("[KAFKA CONSUMER] Nhận event DELETE_PRODUCT ID: {}", productIdStr);
        try {
            // ES document ID là String(productId), khớp với cách tạo trong listenProductSync
            String docId = productIdStr.trim();
            productSearchRepository.deleteById(docId);
            log.info("[ES] Đã xóa document ID={} khỏi Elasticsearch", docId);
        } catch (Exception e) {
            log.error("[KAFKA CONSUMER] Lỗi xóa ES document: {}", e.getMessage());
        }
    }
}