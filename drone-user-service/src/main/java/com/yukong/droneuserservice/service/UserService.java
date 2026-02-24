package com.yukong.droneuserservice.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yukong.droneuserservice.pojo.entity.DroneUser;

public interface UserService extends IService<DroneUser> {
    DroneUser registerUser(DroneUser user);  // 用户注册
    boolean checkUsernameExists(String username);  // 检查用户名是否存在
    DroneUser updateUserProfile(Long userId, DroneUser userProfile);  // 更新用户资料
    DroneUser getUserByUsername(String username);  // 根据用户名获取用户信息
    boolean updatePassword(Long userId, String oldPassword, String newPassword);  // 更新用户密码
    DroneUser authenticateUser(String username, String password);  // 用户认证
}