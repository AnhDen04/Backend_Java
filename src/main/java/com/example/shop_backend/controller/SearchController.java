package com.example.shop_backend.controller;

import com.example.shop_backend.document.ProductDocument;
import com.example.shop_backend.grpc.GrpcSearchClient;
import com.example.shop_backend.service.ProductSearchService;
import com.shop.grpc.search.SearchProductResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/search") // Endpoint gốc xử lý các truy vấn tìm kiếm (Search Engine)
@RequiredArgsConstructor
public class SearchController {

    private final ProductSearchService productSearchService; //Tìm kiếm qua ES trực tiếp
    private final GrpcSearchClient grpcSearchClient;  //Tìm kiếm qua grpc

    /**
     * Endpoint tìm kiếm sản phẩm tích hợp Full-text Search và Fuzzy Search trên Elasticsearch.
     * Hỗ trợ tự động phân trang (Pagination) để tối ưu hóa hiệu năng phản hồi.
     * * @param keyword Từ khóa tìm kiếm do người dùng nhập.
     * @param page Số thứ tự trang hiện tại (Mặc định bắt đầu từ 0).
     * @param size Số lượng bản ghi tối đa trả về trên mỗi trang (Mặc định là 10).
     */
   // Endpoint cũ – tìm qua Elasticsearch trực tiếp
    @GetMapping("/products")
    public ResponseEntity<Page<ProductDocument>> searchProducts(
            @RequestParam String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ResponseEntity.ok(productSearchService.searchProducts(keyword, page, size));
    }

    // Endpoint mới – tìm qua gRPC (giai đoạn 5)
    @GetMapping("/products/grpc")
    public ResponseEntity<SearchProductResponse> searchProductsViaGrpc(
            @RequestParam String keyword,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size) {
        SearchProductResponse response = grpcSearchClient.search(keyword, page, size);
        return ResponseEntity.ok(response);
    }
}