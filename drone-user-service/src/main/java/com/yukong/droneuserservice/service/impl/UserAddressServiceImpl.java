package com.yukong.droneuserservice.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yukong.droneuserservice.mapper.UserAddressMapper;
import com.yukong.droneuserservice.pojo.entity.UserAddress;
import com.yukong.droneuserservice.service.UserAddressService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

@Service
public class UserAddressServiceImpl extends ServiceImpl<UserAddressMapper, UserAddress> implements UserAddressService {
    
    @Autowired
    private UserAddressMapper userAddressMapper;
    
    @Override
    public UserAddress addAddress(UserAddress address) {
        address.setCreateTime(new Date());
        address.setUpdateTime(new Date());
        userAddressMapper.insert(address);
        
        // 如果是默认地址，需要将其他地址设为非默认
        if (address.getIsDefault() != null && address.getIsDefault() == 1) {
            setDefaultAddress(address.getId(), address.getUserId());
        }
        
        return address;
    }
    
    @Override
    public UserAddress updateAddress(UserAddress address) {
        address.setUpdateTime(new Date());
        userAddressMapper.updateById(address);
        
        // 如果是默认地址，需要将其他地址设为非默认
        if (address.getIsDefault() != null && address.getIsDefault() == 1) {
            setDefaultAddress(address.getId(), address.getUserId());
        }
        
        return address;
    }
    
    @Override
    public boolean deleteAddress(Long addressId, Long userId) {
        QueryWrapper<UserAddress> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("id", addressId);
        queryWrapper.eq("user_id", userId);
        return userAddressMapper.delete(queryWrapper) > 0;
    }
    
    @Override
    public List<UserAddress> getAddressList(Long userId) {
        QueryWrapper<UserAddress> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_id", userId);
        queryWrapper.orderByDesc("is_default"); // 默认地址排在前面
        return userAddressMapper.selectList(queryWrapper);
    }
    
    @Override
    public UserAddress getDefaultAddress(Long userId) {
        QueryWrapper<UserAddress> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_id", userId);
        queryWrapper.eq("is_default", 1);
        return userAddressMapper.selectOne(queryWrapper);
    }
    
    @Override
    public boolean setDefaultAddress(Long addressId, Long userId) {
        // 将该用户的所有地址设为非默认
        UserAddress updateAddress = new UserAddress();
        updateAddress.setIsDefault(0);
        
        QueryWrapper<UserAddress> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("user_id", userId);
        userAddressMapper.update(updateAddress, queryWrapper);
        
        // 将指定地址设为默认
        UserAddress defaultAddress = new UserAddress();
        defaultAddress.setId(addressId);
        defaultAddress.setIsDefault(1);
        defaultAddress.setUpdateTime(new Date());
        
        return userAddressMapper.updateById(defaultAddress) > 0;
    }
}