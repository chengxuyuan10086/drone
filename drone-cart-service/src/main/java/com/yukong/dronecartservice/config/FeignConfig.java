package com.yukong.dronecartservice.config;

import com.yukong.dronecommon.util.AuthHeaderUtil;
import feign.RequestInterceptor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class FeignConfig {
    
    @Bean
    public RequestInterceptor requestInterceptor() {
        return AuthHeaderUtil.createAuthRequestInterceptor();
    }
}