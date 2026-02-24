package com.yukong.dronegatewayservice.filter;

import com.yukong.dronecommon.util.JwtUtils;
import com.yukong.dronecommon.util.RsaUtils;
import io.jsonwebtoken.Claims;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.core.Ordered;
import org.springframework.core.io.buffer.DataBuffer;
import org.springframework.http.HttpStatus;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.context.ReactiveSecurityContextHolder;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;
import org.springframework.web.server.ServerWebExchange;
import org.springframework.web.server.WebFilter;
import org.springframework.web.server.WebFilterChain;
import reactor.core.publisher.Mono;

@Component
public class JwtVerificationFilter implements WebFilter, Ordered {

    private static final Logger logger = LoggerFactory.getLogger(JwtVerificationFilter.class);

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, WebFilterChain chain) {
        ServerHttpRequest request = exchange.getRequest();
        String requestPath = request.getURI().getPath();

        // 获取Authorization头部
        String authHeader = request.getHeaders().getFirst("Authorization");
        System.out.println("JwtVerificationFilter - Processing request: " + requestPath);
        System.out.println("JwtVerificationFilter - Authorization header: " + authHeader);

        // 检查是否是公共路径，如果是则跳过JWT验证
        if (isPublicUri(requestPath)) {
            System.out.println("JwtVerificationFilter - Public URI, skipping JWT validation: " + requestPath);
            return chain.filter(exchange);
        }

        if (authHeader == null || !authHeader.startsWith("Bearer ")) {
            System.out.println("JwtVerificationFilter - No Authorization header or not Bearer format, continuing: " + requestPath);
            // 如果没有Authorization头或不是Bearer格式，继续处理，让具体服务处理权限
            return chain.filter(exchange);
        }

        String token = authHeader.substring(7); // 移除 "Bearer " 前缀

        try {
            // 验证JWT令牌
            if (JwtUtils.isTokenExpired(token)) {
                System.out.println("JwtVerificationFilter - Token expired: " + requestPath);
                logger.warn("Token已过期: {}", requestPath);
                return handleUnauthorized(exchange, "Token已过期");
            }

            // 解析JWT并获取用户信息
            Claims claims = JwtUtils.getClaimsFromToken(token);
            String username = (String) claims.get("username");
            Object userIdObj = claims.get("userId");

            System.out.println("JwtVerificationFilter - Successfully parsed user: " + username + ", requestPath: " + requestPath);

            if (username != null) {
                // 创建认证对象
                UsernamePasswordAuthenticationToken authToken = new UsernamePasswordAuthenticationToken(
                        username, 
                        "", 
                        AuthorityUtils.commaSeparatedStringToAuthorityList(getUserAuthorities())
                );

                // 将认证信息设置到安全上下文中
                System.out.println("JwtVerificationFilter - Setting authentication in security context: " + username);
                return chain.filter(exchange).contextWrite(
                    ReactiveSecurityContextHolder.withAuthentication(authToken)
                );
            } else {
                System.out.println("JwtVerificationFilter - Token doesn't contain username: " + requestPath);
                logger.warn("Token中未找到用户名: {}", requestPath);
                return handleUnauthorized(exchange, "无效的Token");
            }
        } catch (Exception e) {
            System.out.println("JwtVerificationFilter - JWT validation failed: " + e.getMessage() + ", requestPath: " + requestPath);
            logger.error("JWT验证失败: {}", e.getMessage());
            return handleUnauthorized(exchange, "JWT验证失败: " + e.getMessage());
        }
    }

    private boolean isPublicUri(String uri) {
        // 定义公共接口路径 - 这些路径不需要JWT认证
        boolean isPublic = uri.endsWith("/actuator/health") ||
               uri.contains("/products/") ||
               uri.startsWith("/products") ||
               uri.contains("/marketing/") ||
               uri.startsWith("/marketing") ||
               uri.contains("/login") ||
               uri.equals("/login") ||
               uri.contains("/users/register") ||
               uri.startsWith("/users/register") ||
               uri.contains("/reviews/") ||
               uri.startsWith("/reviews") ||
               uri.contains("/images/") ||
               uri.startsWith("/images") ||
               uri.contains("/videos/") ||
               uri.startsWith("/videos") ||
               uri.equals("/payments/callback") ||
               uri.equals("/payments/notify/alipay") ||
               uri.equals("/payments/notify/wechat");
               
        if(isPublic) {
            System.out.println("JwtVerificationFilter - Identified as public URI: " + uri);
        }
        return isPublic;
    }

    private String getUserAuthorities() {
        // 为网关验证返回基本用户权限
        return "ROLE_USER";
    }

    private Mono<Void> handleUnauthorized(ServerWebExchange exchange, String message) {
        ServerHttpResponse response = exchange.getResponse();
        response.setStatusCode(HttpStatus.UNAUTHORIZED);
        
        String jsonResponse = "{\"code\":401,\"message\":\"" + message + "\"}";
        DataBuffer buffer = response.bufferFactory().wrap(jsonResponse.getBytes());
        
        response.getHeaders().add("Content-Type", "application/json;charset=UTF-8");
        return response.writeWith(Mono.just(buffer));
    }

    @Override
    public int getOrder() {
        return -100; // 设置较高的优先级，确保在安全配置之前执行
    }
}