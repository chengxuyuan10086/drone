package com.yukong.droneuserservice.controller;

import com.yukong.dronecommon.dto.ApiResponse;
import com.yukong.dronecommon.dto.UserLoginRequest;
import com.yukong.dronecommon.dto.UserLoginResponse;
import com.yukong.dronecommon.util.JwtUtils;
import com.yukong.dronecommon.util.RsaUtils;
import com.yukong.droneuserservice.pojo.entity.DroneUser;
import com.yukong.droneuserservice.service.UserService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

/**
 * 登录控制器
 * 专门处理用户登录相关请求
 */
@RestController
@RequestMapping
public class LoginController {

    private static final Logger logger = LoggerFactory.getLogger(LoginController.class);

    @Autowired
    private UserService userService;

    /**
     * 用户登录接口
     */
    @PostMapping("/login")
    public ResponseEntity<ApiResponse<UserLoginResponse>> login(@RequestBody UserLoginRequest loginRequest) {
        logger.info("收到登录请求: {}", loginRequest.getUsername());
        try {
            // 验证用户凭据
            DroneUser user = userService.authenticateUser(loginRequest.getUsername(), loginRequest.getPassword());
            if (user != null) {
                // 生成JWT令牌 - 使用RS512算法和RSA私钥
                Map<String, Object> claims = new HashMap<>();
                claims.put("username", user.getName());
                claims.put("userId", user.getId());
                String token = JwtUtils.generateToken(claims);

                UserLoginResponse response = new UserLoginResponse(token, null, user.getId(), user.getName());
                logger.info("用户登录成功: {}", user.getName());
                return ResponseEntity.ok(ApiResponse.success(response));
            } else {
                return ResponseEntity.ok(ApiResponse.error("用户名或密码错误"));
            }
        } catch (Exception e) {
            e.printStackTrace();
            logger.error("登录失败", e);
            return ResponseEntity.ok(ApiResponse.error("登录失败: " + e.getMessage()));
        }
    }
}