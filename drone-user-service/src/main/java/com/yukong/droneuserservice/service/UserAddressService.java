package com.yukong.droneuserservice.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.yukong.droneuserservice.pojo.entity.UserAddress;

import java.util.List;

public interface UserAddressService extends IService<UserAddress> {
    
    /**
     * 添加用户地址
     * @param address 地址信息
     * @return 添加的地址
     */
    UserAddress addAddress(UserAddress address);
    
    /**
     * 更新用户地址
     * @param address 地址信息
     * @return 更新的地址
     */
    UserAddress updateAddress(UserAddress address);
    
    /**
     * 删除用户地址
     * @param addressId 地址ID
     * @param userId 用户ID
     * @return 是否删除成功
     */
    boolean deleteAddress(Long addressId, Long userId);
    
    /**
     * 获取用户地址列表
     * @param userId 用户ID
     * @return 地址列表
     */
    List<UserAddress> getAddressList(Long userId);
    
    /**
     * 获取用户默认地址
     * @param userId 用户ID
     * @return 默认地址
     */
    UserAddress getDefaultAddress(Long userId);
    
    /**
     * 设置默认地址
     * @param addressId 地址ID
     * @param userId 用户ID
     * @return 是否设置成功
     */
    boolean setDefaultAddress(Long addressId, Long userId);
}