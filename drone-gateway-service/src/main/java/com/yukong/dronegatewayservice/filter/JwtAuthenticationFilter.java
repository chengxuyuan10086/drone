package com.yukong.dronegatewayservice.filter;

import com.yukong.dronecommon.util.JwtUtils;
import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

/**
 * 基于WebFlux的JWT认证过滤器
 * 用于验证请求中的JWT令牌
 */
@Component
public class JwtAuthenticationFilter implements GlobalFilter, Ordered {

    // 不需要认证的路径列表
    private static final String[] EXCLUDE_PATHS = {
            "/login",
            "/api/login",
            "/users/register",
            "/api/users/register",
            "/products",
            "/api/products",
            "/images",
            "/api/images",
            "/videos",
            "/api/videos",
            "/marketing",
            "/api/marketing",
            "/reviews",
            "/api/reviews",
            "/favicon.ico"
    };

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        ServerHttpRequest request = exchange.getRequest();
        String path = request.getURI().getPath();

        // 检查是否是不需要认证的路径
        if (isExcludedPath(path)) {
            return chain.filter(exchange);
        }

        // 获取Authorization头
        String authHeader = request.getHeaders().getFirst("Authorization");

        // 检查Authorization头是否存在且格式正确
        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            return unauthorized(exchange);
        }

        // 提取并验证JWT令牌
            String token = authHeader.substring(7);
            try {
                // 验证令牌是否过期
                if (JwtUtils.isTokenExpired(token)) {
                    return unauthorized(exchange);
                }

                // 从令牌中获取用户信息
                String username = JwtUtils.getUsernameFromToken(token);
                Long userId = JwtUtils.getUserIdFromToken(token);

                // 将用户信息添加到请求头中，供后续服务使用
                ServerHttpRequest mutatedRequest = request.mutate()
                        .header("X-User-Name", username)
                        .header("X-User-Id", userId.toString())
                        .build();

                return chain.filter(exchange.mutate().request(mutatedRequest).build());
            } catch (Exception e) {
                // 令牌验证失败
                return unauthorized(exchange);
            }
    }

    /**
     * 检查路径是否需要排除认证
     */
    private boolean isExcludedPath(String path) {
        for (String excludedPath : EXCLUDE_PATHS) {
            if (path.equals(excludedPath) || path.startsWith(excludedPath + "/")) {
                return true;
            }
        }
        return false;
    }

    /**
     * 返回401未授权响应
     */
    private Mono<Void> unauthorized(ServerWebExchange exchange) {
        ServerHttpResponse response = exchange.getResponse();
        response.setStatusCode(HttpStatus.UNAUTHORIZED);
        return response.setComplete();
    }

    @Override
    public int getOrder() {
        // 设置过滤器的执行顺序，认证过滤器应该在其他过滤器之前执行
        return -100;
    }
}
