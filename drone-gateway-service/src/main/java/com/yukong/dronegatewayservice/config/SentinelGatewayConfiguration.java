package com.yukong.dronegatewayservice.config;


import com.alibaba.csp.sentinel.adapter.gateway.sc.callback.BlockRequestHandler;
import com.alibaba.csp.sentinel.adapter.gateway.sc.callback.GatewayCallbackManager;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.yukong.dronecommon.dto.ApiResponse;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.web.reactive.function.BodyInserters;
import org.springframework.web.reactive.function.server.ServerResponse;
import org.springframework.web.server.ServerWebExchange;
import reactor.core.publisher.Mono;

import jakarta.annotation.PostConstruct;


@Configuration
public class SentinelGatewayConfiguration {
    
    private final ObjectMapper objectMapper = new ObjectMapper();

    @PostConstruct
    public void doInit() {
        // 自定义限流响应
        BlockRequestHandler blockRequestHandler = new BlockRequestHandler() {
            @Override
            public Mono<ServerResponse> handleRequest(ServerWebExchange exchange, Throwable t) {
                ApiResponse<String> response = ApiResponse.error(429, "请求过于频繁，请稍后再试");
                return ServerResponse.status(HttpStatus.TOO_MANY_REQUESTS)
                        .contentType(MediaType.APPLICATION_JSON)
                        .body(BodyInserters.fromValue(response));
            }
        };
        GatewayCallbackManager.setBlockHandler(blockRequestHandler);
    }
}