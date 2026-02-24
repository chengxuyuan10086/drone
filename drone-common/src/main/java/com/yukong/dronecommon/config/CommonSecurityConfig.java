package com.yukong.dronecommon.config;

import com.yukong.dronecommon.filter.TokenValidateFilter;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.config.annotation.web.configuration.EnableWebSecurity;
import org.springframework.security.config.http.SessionCreationPolicy;
import org.springframework.security.web.SecurityFilterChain;
import org.springframework.security.web.authentication.UsernamePasswordAuthenticationFilter;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * 公共安全配置类
 * 配置跨域和其他安全相关设置
 */
@Configuration
@EnableWebSecurity
public class CommonSecurityConfig {

    @Bean
    public TokenValidateFilter tokenValidateFilter() {
        return new TokenValidateFilter();
    }

    @Bean
    public SecurityFilterChain securityFilterChain(HttpSecurity http) throws Exception {
        http
            .authorizeHttpRequests(authz -> authz
                // 允许公共访问的路径 - 首页、商品页、商品详情页等
                .requestMatchers("/actuator/**").permitAll()
                .requestMatchers("/login").permitAll()  // 登录接口
                .requestMatchers("/users/register").permitAll()  // 注册接口
                .requestMatchers("/users/profile/**").permitAll()  // 用户信息（只读）
                .requestMatchers("/products/**").permitAll()  // 所有商品相关接口
                .requestMatchers("/marketing/**").permitAll()  // 所有营销相关接口（轮播图、视频、优惠券等）
                .requestMatchers("/reviews/**").permitAll()  // 评价相关接口
                .requestMatchers("/images/**").permitAll()  // 图片资源
                .requestMatchers("/videos/**").permitAll()  // 视频资源
                // 支付相关接口 - 更精确的配置
                .requestMatchers("/payments/callback").permitAll()  // 支付回调接口（第三方支付平台调用）
                .requestMatchers("/payments/notify/alipay").permitAll()  // 支付宝回调接口
                .requestMatchers("/payments/notify/wechat").permitAll()  // 微信支付回调接口
                .requestMatchers("/payments/**").authenticated()  // 其他支付相关接口需要认证
                // 需要认证的路径
                .requestMatchers("/carts/**").authenticated()  // 购物车需要认证
                .requestMatchers("/favorites/**").authenticated()  // 收藏需要认证
                .requestMatchers("/orders/**").authenticated()  // 订单需要认证
                .requestMatchers("/users/address/**").authenticated()  // 用户地址需要认证
                .requestMatchers("/media-library/**").authenticated()  // 媒体库需要认证
                // 其他所有请求都需要认证
                .anyRequest().authenticated()
            )
            .csrf(csrf -> csrf.disable())
            .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
            .addFilterBefore(tokenValidateFilter(), UsernamePasswordAuthenticationFilter.class);

        return http.build();
    }

    @Bean
    public WebMvcConfigurer corsConfigurer() {
        return new WebMvcConfigurer() {
            @Override
            public void addCorsMappings(CorsRegistry registry) {
                registry.addMapping("/**")
                        .allowedOriginPatterns("*")
                        .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS", "HEAD")
                        .allowedHeaders("*")
                        .allowCredentials(true);
            }
        };
    }
}