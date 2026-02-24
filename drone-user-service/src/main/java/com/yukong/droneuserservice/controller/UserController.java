package com.yukong.droneuserservice.controller;

import com.alibaba.csp.sentinel.annotation.SentinelResource;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.yukong.dronecommon.dto.ApiResponse;
import com.yukong.dronecommon.exception.UserException;
import com.yukong.dronecommon.handler.SentinelBlockHandler;
import com.yukong.dronecommon.util.JwtUtils;
import com.yukong.droneuserservice.pojo.entity.DroneUser;
import com.yukong.droneuserservice.pojo.entity.UserAddress;
import com.yukong.droneuserservice.service.UserService;
import com.yukong.droneuserservice.service.UserAddressService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import jakarta.servlet.http.HttpServletRequest;
import java.util.List;

@RestController
@RequestMapping("/users")
public class UserController {

    private static final Logger logger = LoggerFactory.getLogger(UserController.class);

    @Autowired
    private UserService userService;
    
    @Autowired
    private UserAddressService userAddressService;
    
    @Autowired
    private JwtUtils jwtUtils;

    /**
     * 用户注册接口
     */
    @PostMapping("/register")
    @SentinelResource(value = "userRegister", blockHandler = "handleBlockException", blockHandlerClass = SentinelBlockHandler.class)
    public ResponseEntity<ApiResponse<DroneUser>> register(@RequestBody DroneUser user) {
        logger.info("收到注册请求: {}", user.getName());
        try {
            DroneUser registeredUser = userService.registerUser(user);
            logger.info("用户注册成功: {}", registeredUser.getName());
            return ResponseEntity.ok(ApiResponse.success(registeredUser));
        } catch (UserException e) {
            logger.warn("用户注册失败: {}", e.getMessage());
            return ResponseEntity.ok(ApiResponse.error(e.getCode(), e.getMessage()));
        } catch (Exception e) {
            logger.error("注册失败", e);
            return ResponseEntity.badRequest().body(ApiResponse.error("注册失败: " + e.getMessage()));
        }
    }

    /**
     * 获取指定用户信息
     */
    // 在 getUserProfile 中过滤敏感信息
    @GetMapping("/profile/{userId}")
    @SentinelResource(value = "getUserProfile", blockHandler = "handleBlockException", blockHandlerClass = SentinelBlockHandler.class)
    public ResponseEntity<ApiResponse<DroneUser>> getUserProfile(@PathVariable Long userId) {
        try {
            DroneUser user = userService.getById(userId);
            if (user != null) {
                user.setPassword(null);
                return ResponseEntity.ok(ApiResponse.success(user));
            }
            return ResponseEntity.ok(ApiResponse.error(UserException.USER_NOT_FOUND, "用户不存在"));
        } catch (UserException e) {
            return ResponseEntity.ok(ApiResponse.error(e.getCode(), e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.ok(ApiResponse.error("获取用户信息失败: " + e.getMessage()));
        }
    }


    /**
     * 获取当前登录用户信息
     */
    @GetMapping("/info")
    @SentinelResource(value = "getCurrentUserInfo", blockHandler = "handleBlockException", blockHandlerClass = SentinelBlockHandler.class)
    public ResponseEntity<ApiResponse<DroneUser>> getCurrentUserInfo(HttpServletRequest request) {
        String token = extractTokenFromRequest(request);
        if (token != null) {
            String username = jwtUtils.getUsernameFromToken(token);
            if (username != null && !jwtUtils.isTokenExpired(token)) {
                // 根据用户名查询完整用户信息
                DroneUser currentUser = userService.getOne(new QueryWrapper<DroneUser>()
                        .lambda().eq(DroneUser::getName, username));
                if (currentUser != null) {
                    currentUser.setPassword(null); // 过滤密码信息
                    return ResponseEntity.ok(ApiResponse.success(currentUser));
                }
            }
        }
        return ResponseEntity.ok(ApiResponse.error(UserException.NOT_LOGIN, "未登录"));
    }

    /**
     * 更新用户信息
     */
    @PutMapping("/profile")
    @SentinelResource(value = "updateProfile", blockHandler = "handleBlockException", blockHandlerClass = SentinelBlockHandler.class)
    public ResponseEntity<ApiResponse<String>> updateProfile(@RequestBody DroneUser user, HttpServletRequest request) {
        String token = extractTokenFromRequest(request);
        if (token != null) {
            String username = jwtUtils.getUsernameFromToken(token);
            if (username != null && !jwtUtils.isTokenExpired(token)) {
                // 确保只能更新自己的信息
                DroneUser currentUser = userService.getOne(new QueryWrapper<DroneUser>()
                        .lambda().eq(DroneUser::getName, username));

                if (currentUser != null) {
                    user.setId(currentUser.getId());
                    DroneUser updatedUser = userService.updateUserProfile(currentUser.getId(), user);
                    if (updatedUser != null) {
                        return ResponseEntity.ok(ApiResponse.success("更新成功"));
                    }
                }
            }
        }
        return ResponseEntity.ok(ApiResponse.error(UserException.NOT_LOGIN, "未登录或用户不存在"));
    }
    
    /**
     * 更新用户密码
     */
    @PutMapping("/password")
    @SentinelResource(value = "updatePassword", blockHandler = "handleBlockException", blockHandlerClass = SentinelBlockHandler.class)
    public ResponseEntity<ApiResponse<String>> updatePassword(
            @RequestParam String oldPassword,
            @RequestParam String newPassword,
            HttpServletRequest request) {
        
        String token = extractTokenFromRequest(request);
        if (token != null) {
            String username = jwtUtils.getUsernameFromToken(token);
            if (username != null && !jwtUtils.isTokenExpired(token)) {
                // 根据用户名查询完整用户信息
                DroneUser currentUser = userService.getUserByUsername(username);
                
                if (currentUser != null) {
                    try {
                        boolean result = userService.updatePassword(currentUser.getId(), oldPassword, newPassword);
                        if (result) {
                            return ResponseEntity.ok(ApiResponse.success("密码更新成功"));
                        }
                    } catch (UserException e) {
                        return ResponseEntity.ok(ApiResponse.error(e.getCode(), e.getMessage()));
                    }
                }
            }
        }
        
        return ResponseEntity.ok(ApiResponse.error(UserException.NOT_LOGIN, "未登录或用户不存在"));
    }
    
    /**
     * 根据用户名获取公开用户信息
     */
    @GetMapping("/public/{username}")
    @SentinelResource(value = "getPublicUserInfo", blockHandler = "handleBlockException", blockHandlerClass = SentinelBlockHandler.class)
    public ResponseEntity<ApiResponse<DroneUser>> getPublicUserInfo(@PathVariable String username) {
        try {
            DroneUser user = userService.getUserByUsername(username);
            if (user != null) {
                // 清除敏感信息
                user.setPassword(null);
                return ResponseEntity.ok(ApiResponse.success(user));
        }
        } catch (UserException e) {
            return ResponseEntity.ok(ApiResponse.error(e.getCode(), e.getMessage()));
        }
        return ResponseEntity.ok(ApiResponse.error(UserException.USER_NOT_FOUND, "用户不存在"));
    }
    
    // 地址管理相关接口
    
    /**
     * 添加用户地址
     */
    @PostMapping("/addresses")
    @SentinelResource(value = "addAddress", blockHandler = "handleBlockException", blockHandlerClass = SentinelBlockHandler.class)
    public ResponseEntity<ApiResponse<UserAddress>> addAddress(@RequestBody UserAddress address, HttpServletRequest request) {
        String token = extractTokenFromRequest(request);
        if (token != null) {
            String username = jwtUtils.getUsernameFromToken(token);
            if (username != null && !jwtUtils.isTokenExpired(token)) {
                // 设置用户ID到地址中
                DroneUser currentUser = userService.getOne(new QueryWrapper<DroneUser>()
                        .lambda().eq(DroneUser::getName, username));
                if (currentUser != null) {
                    address.setUserId(currentUser.getId());
                }
            }
        }
        try {
            UserAddress savedAddress = userAddressService.addAddress(address);
            return ResponseEntity.ok(ApiResponse.success(savedAddress));
        } catch (Exception e) {
            return ResponseEntity.ok(ApiResponse.error("添加地址失败: " + e.getMessage()));
        }
    }
    
    /**
     * 更新用户地址
     */
    @PutMapping("/addresses")
    @SentinelResource(value = "updateAddress", blockHandler = "handleBlockException", blockHandlerClass = SentinelBlockHandler.class)
    public ResponseEntity<ApiResponse<UserAddress>> updateAddress(@RequestBody UserAddress address, HttpServletRequest request) {
        String token = extractTokenFromRequest(request);
        if (token != null) {
            String username = jwtUtils.getUsernameFromToken(token);
            if (username != null && !jwtUtils.isTokenExpired(token)) {
                // 确保只能更新当前用户地址
                DroneUser currentUser = userService.getOne(new QueryWrapper<DroneUser>()
                        .lambda().eq(DroneUser::getName, username));
                if (currentUser != null) {
                    // 检查地址是否属于当前用户
                    UserAddress existingAddress = userAddressService.getById(address.getId());
                    if (existingAddress != null && existingAddress.getUserId().equals(currentUser.getId())) {
                        address.setUserId(currentUser.getId());
                    } else {
                        return ResponseEntity.ok(ApiResponse.error("无权修改该地址"));
                    }
                } else {
                    return ResponseEntity.ok(ApiResponse.error("用户未登录"));
                }
            } else {
                return ResponseEntity.ok(ApiResponse.error("无效的认证令牌"));
            }
        }
        try {
            UserAddress updatedAddress = userAddressService.updateAddress(address);
            return ResponseEntity.ok(ApiResponse.success(updatedAddress));
        } catch (Exception e) {
            return ResponseEntity.ok(ApiResponse.error("更新地址失败: " + e.getMessage()));
        }
    }
    
    /**
     * 删除用户地址
     */
    @DeleteMapping("/addresses/{addressId}")
    @SentinelResource(value = "deleteAddress", blockHandler = "handleBlockException", blockHandlerClass = SentinelBlockHandler.class)
    public ResponseEntity<ApiResponse<String>> deleteAddress(
            @PathVariable Long addressId,
            HttpServletRequest request) {
        String token = extractTokenFromRequest(request);
        if (token != null) {
            String username = jwtUtils.getUsernameFromToken(token);
            if (username != null && !jwtUtils.isTokenExpired(token)) {
                // 确保只能删除当前用户地址
                DroneUser currentUser = userService.getOne(new QueryWrapper<DroneUser>()
                        .lambda().eq(DroneUser::getName, username));
                if (currentUser != null) {
                    boolean result = userAddressService.deleteAddress(addressId, currentUser.getId());
                    if (result) {
                        return ResponseEntity.ok(ApiResponse.success("删除成功"));
                    } else {
                        return ResponseEntity.ok(ApiResponse.error("删除失败或地址不属于当前用户"));
                    }
                }
            }
        }
        return ResponseEntity.ok(ApiResponse.error("用户未登录"));
    }
    
    /**
     * 获取用户地址列表
     */
    @GetMapping("/addresses/{userId}")
    @SentinelResource(value = "getAddressList", blockHandler = "handleBlockException", blockHandlerClass = SentinelBlockHandler.class)
    public ResponseEntity<ApiResponse<List<UserAddress>>> getAddressList(@PathVariable Long userId, HttpServletRequest request) {
        String token = extractTokenFromRequest(request);
        if (token != null) {
            String username = jwtUtils.getUsernameFromToken(token);
            if (username != null && !jwtUtils.isTokenExpired(token)) {
                // 只能获取当前用户的地址
                DroneUser currentUser = userService.getOne(new QueryWrapper<DroneUser>()
                        .lambda().eq(DroneUser::getName, username));
                if (currentUser != null && currentUser.getId().equals(userId)) {
                    try {
                        List<UserAddress> addresses = userAddressService.getAddressList(userId);
                        return ResponseEntity.ok(ApiResponse.success(addresses));
                    } catch (Exception e) {
                        return ResponseEntity.ok(ApiResponse.error("获取地址列表失败: " + e.getMessage()));
                    }
                } else {
                    return ResponseEntity.ok(ApiResponse.error("无权访问该用户地址列表"));
                }
            }
        }
        return ResponseEntity.ok(ApiResponse.error("用户未登录"));
    }
    
    /**
     * 获取用户默认地址
     */
    @GetMapping("/addresses/default/{userId}")
    @SentinelResource(value = "getDefaultAddress", blockHandler = "handleBlockException", blockHandlerClass = SentinelBlockHandler.class)
    public ResponseEntity<ApiResponse<UserAddress>> getDefaultAddress(@PathVariable Long userId, HttpServletRequest request) {
        String token = extractTokenFromRequest(request);
        if (token != null) {
            String username = jwtUtils.getUsernameFromToken(token);
            if (username != null && !jwtUtils.isTokenExpired(token)) {
                // 只能获取当前用户的默认地址
                DroneUser currentUser = userService.getOne(new QueryWrapper<DroneUser>()
                        .lambda().eq(DroneUser::getName, username));
                if (currentUser != null && currentUser.getId().equals(userId)) {
                    try {
                        UserAddress address = userAddressService.getDefaultAddress(userId);
                        if (address != null) {
                            return ResponseEntity.ok(ApiResponse.success(address));
                        }
                        return ResponseEntity.ok(ApiResponse.error("未设置默认地址"));
                    } catch (Exception e) {
                        return ResponseEntity.ok(ApiResponse.error("获取默认地址失败: " + e.getMessage()));
                    }
                } else {
                    return ResponseEntity.ok(ApiResponse.error("无权访问该用户地址信息"));
                }
            }
        }
        return ResponseEntity.ok(ApiResponse.error("用户未登录"));
    }
    
    /**
     * 设置默认地址
     */
    @PutMapping("/addresses/default/{addressId}")
    @SentinelResource(value = "setDefaultAddress", blockHandler = "handleBlockException", blockHandlerClass = SentinelBlockHandler.class)
    public ResponseEntity<ApiResponse<String>> setDefaultAddress(
            @PathVariable Long addressId,
            HttpServletRequest request) {
        String token = extractTokenFromRequest(request);
        if (token != null) {
            String username = jwtUtils.getUsernameFromToken(token);
            if (username != null && !jwtUtils.isTokenExpired(token)) {
                DroneUser currentUser = userService.getOne(new QueryWrapper<DroneUser>()
                        .lambda().eq(DroneUser::getName, username));
                if (currentUser != null) {
                    boolean result = userAddressService.setDefaultAddress(addressId, currentUser.getId());
                    if (result) {
                        return ResponseEntity.ok(ApiResponse.success("设置成功"));
                    } else {
                        return ResponseEntity.ok(ApiResponse.error("设置失败"));
                    }
                }
            }
        }
        return ResponseEntity.ok(ApiResponse.error("用户未登录"));
    }
    
    /**
     * 从请求中提取JWT令牌
     */
    private String extractTokenFromRequest(HttpServletRequest request) {
        String bearerToken = request.getHeader("Authorization");
        if (bearerToken != null && bearerToken.startsWith("Bearer ")) {
            return bearerToken.substring(7);
        }
        return null;
    }
}