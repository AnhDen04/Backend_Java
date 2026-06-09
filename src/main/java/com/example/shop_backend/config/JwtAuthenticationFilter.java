package com.example.shop_backend.config;

import com.example.shop_backend.service.JwtService;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.stereotype.Component;
import org.springframework.web.filter.OncePerRequestFilter;

import java.io.IOException;

@Component
@RequiredArgsConstructor
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtService jwtService;
    private final UserDetailsService userDetailsService;
    private static final String BEARER_PREFIX = "Bearer ";

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
            throws ServletException, IOException {
        // 1. Trích xuất thông tin từ header Authorization của HTTP Request
        final String authHeader = request.getHeader("Authorization");
        // 2. Bỏ qua filter nếu request không có header Authorization hoặc định dạng không phải Bearer token
        if (authHeader == null || !authHeader.startsWith(BEARER_PREFIX)) {
            filterChain.doFilter(request, response);
            return;
        }
        // 3. Cắt bỏ tiền tố "Bearer " để lấy chuỗi JWT token và giải mã trích xuất username
        final String jwt = authHeader.substring(BEARER_PREFIX.length());
        final String username = jwtService.extractUsername(jwt);
        // 4. Nếu tồn tại username và SecurityContext hiện tại chưa được xác thực (Authentication == null)
        if (username != null && SecurityContextHolder.getContext().getAuthentication() == null) {
            // Truy vấn cơ sở dữ liệu để nạp đối tượng UserDetails tương ứng
            UserDetails userDetails = this.userDetailsService.loadUserByUsername(username);
            // 5. Kiểm tra tính hợp lệ của token. Nếu hợp lệ, tiến hành phân quyền vào SecurityContext
            if (jwtService.isTokenValid(jwt, userDetails)) {
                UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(
                        userDetails, null, userDetails.getAuthorities()
                );
                SecurityContextHolder.getContext().setAuthentication(authToken);
            }
        }
        // Tiếp tục chuỗi filter của Spring Security
        filterChain.doFilter(request, response);
    }
}