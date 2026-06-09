package com.example.shop_backend.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/redis-test")
@RequiredArgsConstructor
public class RedisTestController {

    private final RedisTemplate<String, Object> redisTemplate;

    // Endpoint hỗ trợ ghi dữ liệu dạng Key-Value vào Redis Cache phục vụ mục đích kiểm thử (Testing)
    @GetMapping("/save")
    public String save(@RequestParam String key, @RequestParam String value) {
        redisTemplate.opsForValue().set(key, value);
        return "Tuyệt vời! Đã lưu thành công [" + key + " = " + value + "] vào Redis!";
    }
    // Endpoint hỗ trợ truy xuất cấu trúc dữ liệu từ Redis Cache dựa trên Key chỉ định
    @GetMapping("/get")
    public Object get(@RequestParam String key) {
        return redisTemplate.opsForValue().get(key);
    }
}