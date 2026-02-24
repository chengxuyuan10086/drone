package com.yukong.dronecartservice.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yukong.dronecartservice.pojo.entity.DroneCart;
import com.yukong.dronecartservice.pojo.vo.CartVO;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

@Mapper
public interface DroneCartMapper extends BaseMapper<DroneCart> {
    List<CartVO> selectCartVOList(Long userId);
}