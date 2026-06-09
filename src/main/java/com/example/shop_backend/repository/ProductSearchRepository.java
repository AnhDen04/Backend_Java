package com.example.shop_backend.repository;

import com.example.shop_backend.document.ProductDocument;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.elasticsearch.annotations.Query;
import org.springframework.data.elasticsearch.repository.ElasticsearchRepository;
import org.springframework.stereotype.Repository;

/**
 * Interface chuyên trách giao tiếp với kho dữ liệu tìm kiếm Elasticsearch.
 * Quản lý các Document 'products' phục vụ cho nghiệp vụ tìm kiếm tốc độ cao.
 */
@Repository
public interface ProductSearchRepository extends ElasticsearchRepository<ProductDocument, String> {

    @Query("{\"multi_match\": {\"query\": \"?0\", \"fields\": [\"name\", \"description\"], \"fuzziness\": \"AUTO\"}}")
    Page<ProductDocument> searchProductByKeyword(String keyword, Pageable pageable);

}