package com.yukong.dronecommon.util;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.yukong.dronecommon.exception.BusinessException;
import com.yukong.dronecommon.pojo.entity.DroneUser;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jws;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.SignatureAlgorithm;
import org.joda.time.DateTime;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;

import java.security.PrivateKey;
import java.security.PublicKey;
import java.util.Map;

/**
 * JWT工具类 - 使用RS512算法和非对称密钥
 */
@Component  // 添加@Component注解，使JwtUtils成为Spring管理的Bean
public class JwtUtils {

    private static final Logger logger = LoggerFactory.getLogger(JwtUtils.class);

    public static final String JWT_KEY_USERNAME = "username";
    public static final String JWT_KEY_USER = "user";
    public static final String JWT_KEY_USER_ID = "userId";
    public static final int EXPIRE_MINUTES = 120;

    /**
     * 私钥加密token - 使用RS512算法
     */
    public static String generateToken(String username, PrivateKey privateKey, int expireMinutes) {
        return Jwts.builder()
                .claim(JWT_KEY_USERNAME, username)
                .setExpiration(DateTime.now().plusMinutes(expireMinutes).toDate())
                .signWith(SignatureAlgorithm.RS512, privateKey)
                .compact();
    }

    /**
     * 使用用户信息生成令牌 - 使用RS512算法
     */
    public static String generateUserToken(DroneUser user, PrivateKey privateKey, int expireMinutes) throws JsonProcessingException {
        String userJson = new ObjectMapper().writeValueAsString(user);
        return Jwts.builder()
                .claim(JWT_KEY_USER, userJson)
                .claim(JWT_KEY_USER_ID, user.getId())
                .claim(JWT_KEY_USERNAME, user.getName())
                .setExpiration(DateTime.now().plusMinutes(expireMinutes).toDate())
                .signWith(SignatureAlgorithm.RS512, privateKey)
                .compact();
    }

    /**
     * 使用声明信息生成令牌 - 使用RS512算法
     */
    public static String generateToken(Map<String, Object> claims, PrivateKey privateKey, int expireMinutes) {
        return Jwts.builder()
                .setClaims(claims)
                .setExpiration(DateTime.now().plusMinutes(expireMinutes).toDate())
                .signWith(SignatureAlgorithm.RS512, privateKey)
                .compact();
    }

    /**
     * 从token解析用户 - 使用RS512算法
     */
    public static String getUsernameFromToken(String token, PublicKey publicKey){
        Jws<Claims> claimsJws = Jwts.parser().setSigningKey(publicKey).parseClaimsJws(token);
        Claims body = claimsJws.getBody();
        String username = (String) body.get(JWT_KEY_USERNAME);
        return username;
    }

    /**
     * 从token解析用户 - 使用RS512算法
     *
     * @param token
     * @param publicKey
     * @return
     * @throws Exception
     */
    public static DroneUser getUserFromToken(String token, PublicKey publicKey) throws JsonProcessingException {
        try {
            // 先检查token是否过期
            if (isTokenExpired(token, publicKey)) {
                throw new BusinessException("Token已过期");
            }
            
            Jws<Claims> claimsJws = Jwts.parser().setSigningKey(publicKey).parseClaimsJws(token);
            Claims body = claimsJws.getBody();
            String userJson = (String) body.get(JWT_KEY_USER);
            if (userJson != null) {
                DroneUser user = new ObjectMapper().readValue(userJson, DroneUser.class);
                return user;
            }
            return null;
        } catch (Exception e) {
            // 记录详细错误信息
            throw new BusinessException("Token解析失败: " + e.getMessage());
        }
    }

    /**
     * 从token解析声明 - 使用RS512算法
     */
    public static Claims getClaimsFromToken(String token, PublicKey publicKey) {
        try {
            Jws<Claims> claimsJws = Jwts.parser().setSigningKey(publicKey).parseClaimsJws(token);
            return claimsJws.getBody();
        } catch (Exception e) {
            throw new BusinessException("Token解析失败: " + e.getMessage());
        }
    }

    /**
     * 从token中获取用户ID - 使用RS512算法
     */
    public static Long getUserIdFromToken(String token, PublicKey publicKey) {
        try {
            Jws<Claims> claimsJws = Jwts.parser().setSigningKey(publicKey).parseClaimsJws(token);
            Claims body = claimsJws.getBody();
            Object userIdObj = body.get(JWT_KEY_USER_ID);
            if (userIdObj instanceof Integer) {
                return ((Integer) userIdObj).longValue();
            } else if (userIdObj instanceof Long) {
                return (Long) userIdObj;
            }
            return null;
        } catch (Exception e) {
            throw new BusinessException("Token解析失败: " + e.getMessage());
        }
    }

    /**
     * 验证token是否过期 - 使用RS512算法
     */
    public static Boolean isTokenExpired(String token, PublicKey publicKey) {
        try {
            Claims claims = getClaimsFromToken(token, publicKey);
            final DateTime expiration = new DateTime(claims.getExpiration());
            return expiration.isBeforeNow();
        } catch (Exception e) {
            // 如果解析失败，可能是token格式错误、签名验证失败或token不存在
            // 这种情况下认为token无效/过期
            logger.debug("Token验证失败: {}", e.getMessage());
            logger.trace("Token验证失败详细信息", e);
            return true;
        }
    }

    /**
     * 使用用户信息生成令牌（简化方法）
     */
    public static String generateUserToken(DroneUser user) throws JsonProcessingException {
        return generateUserToken(user, RsaUtils.getPrivateKey(), EXPIRE_MINUTES);
    }

    /**
     * 使用声明信息生成令牌（简化方法）
     */
    public static String generateToken(Map<String, Object> claims) {
        return generateToken(claims, RsaUtils.getPrivateKey(), EXPIRE_MINUTES);
    }

    /**
     * 从token解析用户信息（简化方法）
     */
    public static DroneUser getUserFromToken(String token) throws JsonProcessingException {
        return getUserFromToken(token, RsaUtils.getPublicKey());
    }

    /**
     * 从token解析声明（简化方法）
     */
    public static Claims getClaimsFromToken(String token) {
        return getClaimsFromToken(token, RsaUtils.getPublicKey());
    }

    /**
     * 从token中获取用户ID（简化方法）
     */
    public static Long getUserIdFromToken(String token) {
        return getUserIdFromToken(token, RsaUtils.getPublicKey());
    }

    /**
     * 验证token是否过期（简化方法）
     */
    public static Boolean isTokenExpired(String token) {
        return isTokenExpired(token, RsaUtils.getPublicKey());
    }
    
    /**
     * 从token获取用户名（简化方法）
     */
    public static String getUsernameFromToken(String token) {
        return getUsernameFromToken(token, RsaUtils.getPublicKey());
    }
}