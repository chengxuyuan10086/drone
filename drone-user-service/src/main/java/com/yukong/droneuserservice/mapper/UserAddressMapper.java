package com.yukong.droneuserservice.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yukong.droneuserservice.pojo.entity.UserAddress;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface UserAddressMapper extends BaseMapper<UserAddress> {
}