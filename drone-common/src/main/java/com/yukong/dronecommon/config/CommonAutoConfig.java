package com.yukong.dronecommon.config;

import com.yukong.dronecommon.handler.GlobalExceptionHandler;
import com.yukong.dronecommon.filter.JwtAuthenticationFilter;
import com.yukong.dronecommon.filter.TokenValidateFilter;
import com.yukong.dronecommon.util.JwtUtils;
import org.springframework.boot.autoconfigure.condition.ConditionalOnMissingBean;
import org.springframework.boot.autoconfigure.condition.ConditionalOnWebApplication;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

/**
 * 公共模块自动配置类
 * 自动注册全局异常处理器和JWT相关组件
 */
@Configuration
public class CommonAutoConfig {

    @Bean
    @ConditionalOnMissingBean(GlobalExceptionHandler.class)
    @ConditionalOnWebApplication(type = ConditionalOnWebApplication.Type.SERVLET)
    public GlobalExceptionHandler globalExceptionHandler() {
        return new GlobalExceptionHandler();
    }
    
    @Bean
    @ConditionalOnMissingBean(BCryptPasswordEncoder.class)
    public BCryptPasswordEncoder bCryptPasswordEncoder() {
        return new BCryptPasswordEncoder();
    }
    
    @Bean
    @ConditionalOnMissingBean(JwtUtils.class)
    public JwtUtils JwtUtils() {
        return new JwtUtils();
    }
    
    @Bean
    @ConditionalOnMissingBean(JwtAuthenticationFilter.class)
    @ConditionalOnWebApplication(type = ConditionalOnWebApplication.Type.SERVLET)
    public JwtAuthenticationFilter jwtAuthenticationFilter(JwtUtils JwtUtils) {
        return new JwtAuthenticationFilter(JwtUtils);
    }
    
    @Bean
    @ConditionalOnMissingBean(TokenValidateFilter.class)
    @ConditionalOnWebApplication(type = ConditionalOnWebApplication.Type.SERVLET)
    public TokenValidateFilter tokenValidateFilter() {
        return new TokenValidateFilter();
    }
}