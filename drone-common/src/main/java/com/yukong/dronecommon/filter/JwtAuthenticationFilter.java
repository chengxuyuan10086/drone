package com.yukong.dronecommon.filter;

import com.yukong.dronecommon.util.JwtUtils;
import io.jsonwebtoken.ExpiredJwtException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import java.io.IOException;

/**
 * JWT认证过滤器
 * 在请求到达控制器之前验证JWT令牌
 */
// 移除@Component注解，因为通过CommonAutoConfig创建Bean
public class JwtAuthenticationFilter extends OncePerRequestFilter {

    private final JwtUtils jwtUtils;
    
    private static final Logger logger = LoggerFactory.getLogger(JwtAuthenticationFilter.class);

    public JwtAuthenticationFilter(JwtUtils jwtUtils) {
        this.jwtUtils = jwtUtils;
    }

    public static final String TOKEN_PREFIX = "Bearer ";
    public static final String HEADER_STRING = "Authorization";

    @Override
    protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain chain)
            throws ServletException, IOException {

        String header = request.getHeader(HEADER_STRING);
        String username = null;
        String authToken = null;

        // 检查Authorization头部是否包含JWT令牌
        if (header != null && header.startsWith(TOKEN_PREFIX)) {
            authToken = header.substring(TOKEN_PREFIX.length());
            try {
                username = jwtUtils.getUsernameFromToken(authToken);
            } catch (IllegalArgumentException e) {
                logger.error("JWT令牌验证时出现错误", e);
            } catch (ExpiredJwtException e) {
                logger.warn("JWT令牌已过期", e);
            } catch (Exception e) {
                logger.error("解析JWT令牌时出现错误", e);
            }
        } else {
            logger.warn("JWT令牌不存在或格式不正确");
        }

        // 如果找到了用户名且请求中没有认证信息
        if (username != null && request.getAttribute("username") == null) {
            // 验证令牌是否有效
            if (!jwtUtils.isTokenExpired(authToken)) {
                // 在请求中设置用户名，以便后续处理
                request.setAttribute("username", username);
            }
        }

        chain.doFilter(request, response);
    }

    // 重写shouldNotFilter方法以排除某些路径
    @Override
    protected boolean shouldNotFilter(HttpServletRequest request) throws ServletException {
        String path = request.getRequestURI();
        // 对于公共API路径，不进行JWT过滤
        return path.startsWith("/api/login") || 
               path.startsWith("/api/users/register") || 
               path.startsWith("/api/products") || 
               path.startsWith("/api/marketing") || 
               path.startsWith("/api/reviews");
    }
}