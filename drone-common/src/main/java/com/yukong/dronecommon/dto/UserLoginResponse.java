package com.yukong.dronecommon.dto;

import lombok.Data;

/**
 * 用户登录响应DTO
 */
@Data
public class UserLoginResponse {
    private String token;
    private String refreshToken;
    private Long userId;
    private String username;
    private String message;
    
    public UserLoginResponse(String token, String refreshToken, Long userId, String username) {
        this.token = token;
        this.refreshToken = refreshToken;
        this.userId = userId;
        this.username = username;
        this.message = "登录成功";
    }
    
    public UserLoginResponse(String message) {
        this.message = message;
    }
}