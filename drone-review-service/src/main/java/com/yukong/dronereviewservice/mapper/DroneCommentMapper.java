package com.yukong.dronereviewservice.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yukong.dronereviewservice.pojo.entity.DroneComment;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface DroneCommentMapper extends BaseMapper<DroneComment> {
    /**
     * 计算指定产品的平均评分
     * @param productId 产品ID
     * @return 平均评分
     */
    @Select("SELECT AVG(rating) FROM drone_comment WHERE product_id = #{productId} AND status = 1 AND rating IS NOT NULL")
    Double selectAvgRating(@Param("productId") Long productId);
}