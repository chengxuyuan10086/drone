package com.yukong.droneuserservice.service.impl;

import com.alibaba.csp.sentinel.annotation.SentinelResource;
import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yukong.dronecommon.exception.UserException;
import com.yukong.dronecommon.handler.SentinelBlockHandler;
import com.yukong.droneuserservice.mapper.DroneUserMapper;
import com.yukong.droneuserservice.pojo.entity.DroneUser;
import com.yukong.droneuserservice.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

import java.util.Date;

@Service
public class UserServiceImpl extends ServiceImpl<DroneUserMapper, DroneUser> implements UserService {
    @Autowired
    private BCryptPasswordEncoder passwordEncoder;

    @Override
    @SentinelResource(value = "registerUser", blockHandler = "handleBlockException", blockHandlerClass = SentinelBlockHandler.class)
    public DroneUser registerUser(DroneUser user) {
        // 检查用户名是否已存在
        if (checkUsernameExists(user.getName())) {
            throw new UserException(UserException.USERNAME_EXISTS, "用户名已存在");
        }

        // 密码加密
        user.setPassword(passwordEncoder.encode(user.getPassword()));
        // 设置默认角色（普通用户）
        user.setRole(2);
        // 设置创建和更新时间
        user.setCreateTime(new Date());
        user.setUpdateTime(new Date());
        // 保存用户
        this.save(user);
        return user;
    }

    @Override
    @SentinelResource(value = "checkUsernameExists", blockHandler = "handleBlockException", blockHandlerClass = SentinelBlockHandler.class)
    public boolean checkUsernameExists(String username) {
        return this.getOne(new QueryWrapper<DroneUser>()
                .lambda().eq(DroneUser::getName, username)) != null;
    }

    @Override
    @SentinelResource(value = "updateUserProfile", blockHandler = "handleBlockException", blockHandlerClass = SentinelBlockHandler.class)
    public DroneUser updateUserProfile(Long userId, DroneUser userProfile) {
        DroneUser existingUser = this.getById(userId);
        if (existingUser == null) {
            throw new UserException(UserException.USER_NOT_FOUND, "用户不存在");
        }
        
        // 更新用户信息
        // 只在提供了用户名且用户名不为空时更新用户名
        if (userProfile.getName() != null && !userProfile.getName().isEmpty()) {
            existingUser.setName(userProfile.getName());
        }
        existingUser.setPhone(userProfile.getPhone());
        existingUser.setEmail(userProfile.getEmail());
        existingUser.setGender(userProfile.getGender());
        existingUser.setBirthday(userProfile.getBirthday());
        // 更新头像
        if (userProfile.getAvatar() != null) {
            existingUser.setAvatar(userProfile.getAvatar());
        }
        existingUser.setUpdateTime(new Date());
        
        this.updateById(existingUser);
        return existingUser;
    }
    
    /**
     * 根据用户名获取用户信息
     * @param username 用户名
     * @return 用户信息
     */
    @Override
    @SentinelResource(value = "getUserByUsername", blockHandler = "handleBlockException", blockHandlerClass = SentinelBlockHandler.class)
    public DroneUser getUserByUsername(String username) {
        DroneUser user = this.getOne(new QueryWrapper<DroneUser>()
                .lambda().eq(DroneUser::getName, username));
        if (user == null) {
            throw new UserException(UserException.USER_NOT_FOUND, "用户不存在");
        }
        return user;
    }
    
    /**
     * 更新用户密码
     * @param userId 用户ID
     * @param oldPassword 旧密码
     * @param newPassword 新密码
     * @return 是否更新成功
     */
    @Override
    @SentinelResource(value = "updatePassword", blockHandler = "handleBlockException", blockHandlerClass = SentinelBlockHandler.class)
    public boolean updatePassword(Long userId, String oldPassword, String newPassword) {
        DroneUser user = this.getById(userId);
        if (user == null) {
            throw new UserException(UserException.USER_NOT_FOUND, "用户不存在");
        }
        
        // 验证旧密码是否正确
        if (!passwordEncoder.matches(oldPassword, user.getPassword())) {
            throw new UserException(UserException.PASSWORD_ERROR, "旧密码错误");
        }
        
        // 更新密码
        user.setPassword(passwordEncoder.encode(newPassword));
        user.setUpdateTime(new Date());
        return this.updateById(user);
    }
    
    /**
     * 用户认证
     * @param username 用户名
     * @param password 密码
     * @return 认证成功的用户信息，认证失败返回null
     */
    @Override
    @SentinelResource(value = "authenticateUser", blockHandler = "handleBlockException", blockHandlerClass = SentinelBlockHandler.class)
    public DroneUser authenticateUser(String username, String password) {
        DroneUser user = this.getOne(new QueryWrapper<DroneUser>()
                .lambda().eq(DroneUser::getName, username));
        if (user != null && passwordEncoder.matches(password, user.getPassword())) {
            // 不返回密码信息
            user.setPassword(null);
            return user;
        }
        return null;
    }
}