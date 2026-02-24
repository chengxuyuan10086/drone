package com.yukong.dronecommon.util;

import com.fasterxml.jackson.core.JsonProcessingException;
import com.yukong.dronecommon.pojo.entity.DroneUser;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.junit.jupiter.api.Assertions.*;

/**
 * JwtUtils工具类测试
 */
@ExtendWith(MockitoExtension.class)
class JwtUtilsTest {

    private DroneUser testUser;

    @BeforeEach
    void setUp() {
        // 初始化测试用户
        testUser = new DroneUser();
        testUser.setId(1L);
        testUser.setName("testuser");
        testUser.setPassword("password123");
        testUser.setRole(2); // 普通用户角色
    }

    /**
     * 测试生成和解析用户令牌
     */
    @Test
    void testGenerateAndParseUserToken() throws JsonProcessingException {
        // 生成令牌
        String token = JwtUtils.generateUserToken(testUser);
        assertNotNull(token, "令牌生成失败");
        assertTrue(token.length() > 0, "令牌长度为0");

        // 解析令牌
        DroneUser parsedUser = JwtUtils.getUserFromToken(token);
        assertNotNull(parsedUser, "令牌解析失败");
        assertEquals(testUser.getId(), parsedUser.getId(), "用户ID不匹配");
        assertEquals(testUser.getName(), parsedUser.getName(), "用户名不匹配");
    }

    /**
     * 测试令牌过期验证
     */
    @Test
    void testTokenExpiration() throws JsonProcessingException {
        // 生成令牌
        String token = JwtUtils.generateUserToken(testUser);
        assertNotNull(token, "令牌生成失败");

        // 验证令牌是否未过期
        boolean isExpired = JwtUtils.isTokenExpired(token);
        assertFalse(isExpired, "令牌不应该过期");
    }

    /**
     * 测试从令牌中获取用户ID
     */
    @Test
    void testGetUserIdFromToken() throws JsonProcessingException {
        // 生成令牌
        String token = JwtUtils.generateUserToken(testUser);
        assertNotNull(token, "令牌生成失败");

        // 从令牌中获取用户ID
        Long userId = JwtUtils.getUserIdFromToken(token);
        assertNotNull(userId, "从令牌中获取用户ID失败");
        assertEquals(testUser.getId(), userId, "用户ID不匹配");
    }

    /**
     * 测试从令牌中获取用户名
     */
    @Test
    void testGetUsernameFromToken() throws JsonProcessingException {
        // 生成令牌
        String token = JwtUtils.generateUserToken(testUser);
        assertNotNull(token, "令牌生成失败");

        // 从令牌中获取用户名
        String username = JwtUtils.getUsernameFromToken(token);
        assertNotNull(username, "从令牌中获取用户名失败");
        assertEquals(testUser.getName(), username, "用户名不匹配");
    }
}
