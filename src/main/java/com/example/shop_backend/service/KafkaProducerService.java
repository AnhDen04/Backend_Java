package com.example.shop_backend.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;

/**
 * Service đảm nhiệm vai trò Publisher (Producer) trong kiến trúc Event-Driven.
 * Phát tán (Publish) các sự kiện hệ thống vào hệ thống Message Broker (Kafka).
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class KafkaProducerService {

    private final KafkaTemplate<String, String> kafkaTemplate;

    // Định nghĩa hằng số cho các Topic để ngăn chặn lỗi Hardcode
    private static final String VIEW_TOPIC = "product-view-topic";
    private static final String SYNC_TOPIC = "product-sync-topic";
    private static final String DELETE_TOPIC = "product-delete-topic"; // Topic mới thêm để xóa

    /**
     * Phát sự kiện ghi nhận lượt tương tác/xem của người dùng đối với một sản phẩm.
     */
    public void sendProductViewEvent(Long productId) {
        String payload = String.format("{\"productId\": %d, \"action\": \"VIEW\"}", productId);
        // Ghi log truy vết luồng sự kiện
        log.info("[KAFKA PRODUCER] Publish Event: VIEW_PRODUCT | Topic: [{}] | Payload: {}", VIEW_TOPIC, payload);
        kafkaTemplate.send(VIEW_TOPIC, payload);
    }

    /**
     * Phát sự kiện kích hoạt quá trình đồng bộ hóa dữ liệu (CQRS Pattern) từ nguồn Write sang nguồn Read.
     */
    public void sendProductSyncMessage(Long productId) {
        String payload = String.valueOf(productId);
        log.info("[KAFKA PRODUCER] Publish Event: SYNC_ELASTICSEARCH | Topic: [{}] | ProductID: {}", SYNC_TOPIC, payload);
        kafkaTemplate.send(SYNC_TOPIC, payload);
    }

    /**
     * Phát sự kiện báo hiệu xóa document khỏi Elasticsearch.
     */
    public void sendProductDeleteMessage(Long productId) {
        String payload = String.valueOf(productId);
        log.info("[KAFKA PRODUCER] Publish Event: DELETE_PRODUCT | Topic: [{}] | ID: {}", DELETE_TOPIC, payload);
        kafkaTemplate.send(DELETE_TOPIC, payload);
    }
}