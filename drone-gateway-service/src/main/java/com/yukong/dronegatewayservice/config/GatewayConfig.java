package com.yukong.dronegatewayservice.config;

import org.springframework.cloud.gateway.filter.ratelimit.KeyResolver;
import org.springframework.cloud.gateway.route.RouteLocator;
import org.springframework.cloud.gateway.route.builder.RouteLocatorBuilder;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.web.reactive.function.server.RequestPredicates;
import org.springframework.web.reactive.function.server.RouterFunction;
import org.springframework.web.reactive.function.server.RouterFunctions;
import org.springframework.web.reactive.function.server.ServerResponse;

/**
 * 网关配置类
 * 用于配置限流、熔断等功能
 */
@Configuration
public class GatewayConfig {

    /**
     * 用户限流键解析器
     * 根据用户ID或请求IP进行限流
     */
    @Bean
    public KeyResolver userKeyResolver() {
        return exchange -> {
            // 尝试从请求头中获取用户ID
            String userId = exchange.getRequest().getHeaders().getFirst("X-User-Id");
            if (userId != null) {
                return reactor.core.publisher.Mono.just(userId);
            }
            // 如果没有用户ID，使用请求IP
            return reactor.core.publisher.Mono.just(
                    exchange.getRequest().getRemoteAddress().getAddress().getHostAddress());
        };
    }

    /**
     * 熔断回退路由配置
     */
    @Bean
    public RouterFunction<ServerResponse> fallbackRoute() {
        return RouterFunctions.route(RequestPredicates.path("/fallback"),
                request -> ServerResponse.status(HttpStatus.SERVICE_UNAVAILABLE)
                        .bodyValue("服务暂时不可用，请稍后重试"));
    }

    /**
     * 自定义路由配置
     */
    @Bean
    public RouteLocator customRouteLocator(RouteLocatorBuilder builder) {
        return builder.routes()
                // 健康检查路由
                .route("health-check", r -> r
                        .path("/health")
                        .and()
                        .predicate(exchange -> {
                            System.out.println("[Gateway] 健康检查请求");
                            return true;
                        })
                        .uri("lb://drone-user-service"))
                .build();
    }
}
