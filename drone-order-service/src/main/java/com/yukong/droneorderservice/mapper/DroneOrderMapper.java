package com.yukong.droneorderservice.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yukong.droneorderservice.pojo.entity.DroneOrder;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface DroneOrderMapper extends BaseMapper<DroneOrder> {
}