package com.yukong.droneproductservice.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yukong.droneproductservice.pojo.entity.ProductCategory;
import org.apache.ibatis.annotations.Mapper;

@Mapper
public interface ProductCategoryMapper extends BaseMapper<ProductCategory> {
}