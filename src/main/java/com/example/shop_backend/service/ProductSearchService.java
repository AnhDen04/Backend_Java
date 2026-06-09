package com.example.shop_backend.service;

import com.example.shop_backend.document.ProductDocument;
import com.example.shop_backend.repository.ProductSearchRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

/**
 * Service xử lý các logic truy vấn dữ liệu liên quan đến hệ thống tìm kiếm (Search Engine Layer).
 * Tách biệt hoàn toàn khỏi luồng CRUD thông thường nhằm đảm bảo nguyên lý Single Responsibility.
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ProductSearchService {

    private final ProductSearchRepository productSearchRepository;

    public Page<ProductDocument> searchProducts(String keyword, int page, int size) {
        log.info("[SEARCH SERVICE] Thực thi truy vấn | Keyword: '{}' | Page: {} | Size: {}", keyword, page, size);
        // Cấu hình đối tượng Pageable của Spring Data
        Pageable pageable = PageRequest.of(page, size);
        // Ủy quyền truy vấn cho Repository tương tác trực tiếp với Elasticsearch cluster
        return productSearchRepository.searchProductByKeyword(keyword, pageable);
    }
}