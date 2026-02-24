package com.yukong.dronecommon.filter;

import com.yukong.dronecommon.pojo.entity.DroneUser;
import com.yukong.dronecommon.util.JwtUtils;
import com.yukong.dronecommon.util.RsaUtils;
import io.jsonwebtoken.Claims;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import jakarta.servlet.http.HttpServletRequest;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.AuthorityUtils;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.GenericFilterBean;

import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

public class TokenValidateFilter extends GenericFilterBean {

    private Logger logger = LoggerFactory.getLogger(TokenValidateFilter.class);

    @Override
    public void doFilter(ServletRequest servletRequest, ServletResponse servletResponse,
                         FilterChain filterChain) throws IOException, ServletException {
        HttpServletRequest request = (HttpServletRequest) servletRequest;
        String requestURI = request.getRequestURI();
        String token = request.getHeader("Authorization");

        logger.debug("TokenValidateFilter - Processing request: {}", requestURI);
        logger.debug("TokenValidateFilter - Token header: {}", token);

        // 对于无需认证的接口，直接放行
        if (isPublicUri(requestURI)) {
            logger.debug("TokenValidateFilter - Public URI, skipping authentication: {}", requestURI);
            filterChain.doFilter(servletRequest, servletResponse);
            return;
        }

        if(token == null){
            logger.debug("TokenValidateFilter - Token is null, continuing without authentication: {}", requestURI);
            // 令牌为空时，继续执行过滤器链，由具体的服务端点处理权限控制
        } else {
            try {
                // 处理 Bearer token 格式
                if (token.startsWith("Bearer ")) {
                    token = token.substring(7);
                }

                // 首先检查token是否过期
                if (JwtUtils.isTokenExpired(token, RsaUtils.getPublicKey())) {
                    logger.debug("TokenValidateFilter - Token expired: {}", requestURI);
                } else {
                    // 尝试解析token获取用户信息
                    DroneUser user = null;
                    
                    // 首先尝试从user字段解析（旧方式）
                    try {
                        user = JwtUtils.getUserFromToken(token, RsaUtils.getPublicKey());
                    } catch (Exception e) {
                        // 如果失败，尝试从claims中直接获取username和userId
                        logger.debug("TokenValidateFilter - Trying to parse from claims: {}", requestURI);
                    }
                    
                    // 如果user字段解析失败，尝试从claims中获取username和userId
                    if (user == null) {
                        try {
                            Claims claims = JwtUtils.getClaimsFromToken(token, RsaUtils.getPublicKey());
                            String username = (String) claims.get("username");
                            Object userIdObj = claims.get("userId");
                            
                            if (username != null) {
                                user = new DroneUser();
                                user.setName(username);
                                
                                if (userIdObj instanceof Integer) {
                                    user.setId(((Integer) userIdObj).longValue());
                                } else if (userIdObj instanceof Long) {
                                    user.setId((Long) userIdObj);
                                }
                                
                                logger.debug("TokenValidateFilter - Successfully parsed user from claims: {}, userId: {}, requestURI: {}", username, user.getId(), requestURI);
                            }
                        } catch (Exception e) {
                            logger.debug("TokenValidateFilter - Failed to parse claims: {}, requestURI: {}", e.getMessage(), requestURI);
                        }
                    }
                    
                    if (user != null) {
                        logger.debug("TokenValidateFilter - Successfully parsed user: {}, requestURI: {}", user.getName(), requestURI);

                        // 验证成功后将令牌交给security
                        UsernamePasswordAuthenticationToken authToken =
                                new UsernamePasswordAuthenticationToken(user.getName(), "",
                                        AuthorityUtils.commaSeparatedStringToAuthorityList(getUserAuthorities(user)));
                        SecurityContextHolder.getContext().setAuthentication(authToken);
                        logger.debug("TokenValidateFilter - Set authentication in security context: {}", user.getName());
                    } else {
                        logger.debug("TokenValidateFilter - Token parsing successful but user info is null: {}", requestURI);
                    }
                }
            } catch (Exception ex) {
                logger.debug("TokenValidateFilter - Token validation failed: {}, requestURI: {}", ex.getMessage(), requestURI);
                logger.error("Token验证失败，继续处理请求: {}，错误信息: {}", requestURI, ex.getMessage());
                // 记录错误但不中断请求，让具体的服务端点处理权限控制
            }
        }
        filterChain.doFilter(servletRequest, servletResponse);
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
            logger.debug("TokenValidateFilter - Identified as public URI: {}", uri);
        }
        return isPublic;
    }

    private String getUserAuthorities(DroneUser user) {
        // 根据用户角色返回权限字符串
        if (user.getRole() != null) {
            switch(user.getRole()) {
                case 0: return "ROLE_ADMIN,ROLE_MERCHANT,ROLE_USER";
                case 1: return "ROLE_MERCHANT,ROLE_USER";
                case 2: return "ROLE_USER";
                default: return "ROLE_USER";
            }
        }
        return "ROLE_USER";
    }
}