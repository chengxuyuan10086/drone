package com.yukong.dronegatewayservice.filter;

import org.springframework.cloud.gateway.filter.GatewayFilterChain;
import org.springframework.cloud.gateway.filter.GlobalFilter;
import org.springframework.core.Ordered;
import org.springframework.http.server.reactive.ServerHttpRequest;
import org.springframework.http.server.reactive.ServerHttpResponse;
import org.springframework.stereotype.Component;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

/**
 * 基于WebFlux的请求日志过滤器
 * 用于记录请求和响应的日志
 */
@Component
public class RequestLoggingFilter implements GlobalFilter, Ordered {

    @Override
    public Mono<Void> filter(ServerWebExchange exchange, GatewayFilterChain chain) {
        ServerHttpRequest request = exchange.getRequest();
        ServerHttpResponse response = exchange.getResponse();

        // 记录请求开始时间
        long startTime = System.currentTimeMillis();

        // 记录请求信息
        System.out.println(String.format("[Gateway] 请求开始 - 路径: %s, 方法: %s, IP: %s",
                request.getURI().getPath(),
                request.getMethod().name(),
                request.getRemoteAddress().getAddress().getHostAddress()));

        // 继续执行后续过滤器
        return chain.filter(exchange).then(Mono.fromRunnable(() -> {
            // 计算请求耗时
            long duration = System.currentTimeMillis() - startTime;

            // 记录响应信息
            System.out.println(String.format("[Gateway] 请求结束 - 路径: %s, 方法: %s, 状态: %d, 耗时: %dms",
                    request.getURI().getPath(),
                    request.getMethod().name(),
                    response.getStatusCode().value(),
                    duration));
        }));
    }

    @Override
    public int getOrder() {
        // 设置过滤器的执行顺序，日志过滤器应该在认证过滤器之前执行
        return -200;
    }
}
