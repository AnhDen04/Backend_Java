package com.example.shop_backend.grpc;

import com.shop.grpc.search.SearchProductRequest;
import com.shop.grpc.search.SearchProductResponse;
import com.shop.grpc.search.SearchServiceGrpc;
import net.devh.boot.grpc.client.inject.GrpcClient;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

/**
 * gRPC Client – Gọi SearchService chạy ở cổng 9090.
 * Config trong application.properties:
 *   grpc.client.searchService.address=static://localhost:9090
 */
@Slf4j
@Component
public class GrpcSearchClient {

    // Inject stub tự động bởi grpc-client-spring-boot-starter
    @GrpcClient("searchService")
    private SearchServiceGrpc.SearchServiceBlockingStub searchStub;

    /**
     * Gọi gRPC tới Search Service để tìm kiếm sản phẩm.
     *
     * @param keyword  Từ khóa tìm kiếm
     * @param page     Số trang (bắt đầu từ 0)
     * @param size     Số lượng mỗi trang
     * @return SearchProductResponse chứa danh sách sản phẩm + totalElements
     */
    public SearchProductResponse search(String keyword, int page, int size) {
        log.info("[gRPC CLIENT] Gọi SearchService | keyword='{}' page={} size={}",
                keyword, page, size);
        SearchProductRequest request = SearchProductRequest.newBuilder()
                .setKeyword(keyword)
                .setPage(page)
                .setSize(size)
                .build();
        SearchProductResponse response = searchStub.searchProducts(request);
        log.info("[gRPC CLIENT] Nhận về {} sản phẩm", response.getTotalElements());
        return response;
    }
}