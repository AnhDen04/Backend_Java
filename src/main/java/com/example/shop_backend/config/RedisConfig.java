package com.example.shop_backend.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.redis.cache.RedisCacheConfiguration;
import org.springframework.data.redis.cache.RedisCacheManager;
import org.springframework.data.redis.connection.RedisConnectionFactory;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.serializer.GenericJackson2JsonRedisSerializer;
import org.springframework.data.redis.serializer.RedisSerializationContext;
import org.springframework.data.redis.serializer.StringRedisSerializer;
import java.time.Duration;

@Configuration
public class RedisConfig {
    // 1. Cấu hình Serializer cho RedisTemplate: Xử lý chuyển đổi cấu trúc dữ liệu Java sang định dạng JSON
    @Bean
    public RedisTemplate<String, Object> redisTemplate(RedisConnectionFactory connectionFactory) {
        RedisTemplate<String, Object> template = new RedisTemplate<>();
        template.setConnectionFactory(connectionFactory);
        // Cấu hình tuần tự hóa (Serialization) cho các key và value
        template.setKeySerializer(new StringRedisSerializer());
        template.setHashKeySerializer(new StringRedisSerializer());
        template.setValueSerializer(new GenericJackson2JsonRedisSerializer());
        template.setHashValueSerializer(new GenericJackson2JsonRedisSerializer());
/*
template.setKeySerializer(new StringRedisSerializzer())
 */
        return template;
    }
    // 2. Cấu hình Serializer cho Spring Cache (@Cacheable)
    @Bean
    public RedisCacheManager cacheManager(RedisConnectionFactory connectionFactory) {
        RedisCacheConfiguration cacheConfig = RedisCacheConfiguration.defaultCacheConfig()
                .serializeKeysWith(RedisSerializationContext.SerializationPair
                        .fromSerializer(new StringRedisSerializer()))
                .serializeValuesWith(RedisSerializationContext.SerializationPair
                        .fromSerializer(new GenericJackson2JsonRedisSerializer()))
                .entryTtl(Duration.ofMinutes(10)); // Cache hết hạn sau 10 phút


        // Cấu hình TTL riêng cho từng cache nếu cần (Kế thừa từ cacheConfig chung)
        RedisCacheConfiguration productDetailConfig = cacheConfig
                .entryTtl(Duration.ofMinutes(30)); // Chi tiết sản phẩm cache 30 phút

        RedisCacheConfiguration productListConfig = cacheConfig
                .entryTtl(Duration.ofMinutes(10)); // Danh sách sản phẩm cache 10 phút

        return RedisCacheManager.builder(connectionFactory)
                .cacheDefaults(cacheConfig) // Mặc định 10 phút
                .withCacheConfiguration("productDetail", productDetailConfig)
                .withCacheConfiguration("productList", productListConfig)
                .build();
    }
}