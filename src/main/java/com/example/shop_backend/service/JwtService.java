package com.example.shop_backend.service;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.stereotype.Service;
import org.springframework.beans.factory.annotation.Value;

import java.security.Key;
import java.util.Date;
import java.util.function.Function;

/**
 * Service độc lập chuyên trách xử lý các thao tác liên quan đến JSON Web Token (JWT)
 * Bao gồm: Khởi tạo, giải mã, và xác thực tính vẹn toàn của chuỗi Token.
 */
@Service
public class JwtService {

    // Nạp khóa bí mật (Secret Key) từ biến môi trường (application.properties)
    @Value("${jwt.secret-key}")
    private String secretKey;
    /**
     * Khởi tạo (Generate) Token mới cho người dùng.
     * Định nghĩa các Payload (Claims) cơ bản và thời hạn hiệu lực (24 giờ).
     */
    public String generateToken(String username) {
        return Jwts.builder()
                .setSubject(username)
                .setIssuedAt(new Date(System.currentTimeMillis()))
                .setExpiration(new Date(System.currentTimeMillis() + 1000 * 60 * 60 * 24))
                .signWith(getSignInKey(), SignatureAlgorithm.HS256)
                .compact();
    }
    /**
     * Trích xuất định danh (Subject/Username) từ chuỗi Token.
     */
    public String extractUsername(String token) {
        return extractClaim(token, Claims::getSubject);
    }
    /**
     * Đối chiếu và kiểm tra tính hợp lệ của Token dựa trên thông tin UserDetails hiện hành và thời hạn.
     */
    public boolean isTokenValid(String token, UserDetails userDetails) {
        final String username = extractUsername(token);
        return (username.equals(userDetails.getUsername())) && !isTokenExpired(token);
    }
    // Kiểm tra xem Token đã vượt quá thời hạn (Expiration Date) hay chưa
    private boolean isTokenExpired(String token) {
        return extractExpiration(token).before(new Date());
    }
    private Date extractExpiration(String token) {
        return extractClaim(token, Claims::getExpiration);
    }
    public <T> T extractClaim(String token, Function<Claims, T> claimsResolver) {
        final Claims claims = extractAllClaims(token);
        return claimsResolver.apply(claims);
    }
    // Giải mã Token thông qua việc đối chiếu với Secret Key
    private Claims extractAllClaims(String token) {
        return Jwts.parserBuilder()
                .setSigningKey(getSignInKey())
                .build()
                .parseClaimsJws(token)
                .getBody();
    }
    // Khởi tạo thuật toán HMAC-SHA từ chuỗi Secret Key dạng Base64
    private Key getSignInKey() {
        byte[] keyBytes = Decoders.BASE64.decode(secretKey);
        return Keys.hmacShaKeyFor(keyBytes);
    }
}