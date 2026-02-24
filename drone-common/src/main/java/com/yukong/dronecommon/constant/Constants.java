package com.yukong.dronecommon.constant;

/**
 * 公共常量类
 */
public class Constants {
    
    /**
     * JWT相关常量
     */
    public static class Jwt {
        public static final String JWT_KEY_USERNAME = "username";
        public static final String JWT_KEY_USER = "user";
        public static final int EXPIRE_MINUTES = 120;
    }
    
    /**
     * 用户角色常量
     */
    public static class UserRole {
        public static final int ADMIN = 0;      // 管理员
        public static final int MERCHANT = 1;   // 商家
        public static final int USER = 2;       // 普通用户
    }
    
    /**
     * 性别常量
     */
    public static class Gender {
        public static final int MALE = 0;       // 男性
        public static final int FEMALE = 1;     // 女性
    }
}