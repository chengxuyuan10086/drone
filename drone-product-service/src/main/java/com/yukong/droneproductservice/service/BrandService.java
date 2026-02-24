package com.yukong.droneproductservice.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yukong.droneproductservice.pojo.entity.DroneBrand;

public interface BrandService {
    /**
     * 分页查询品牌列表
     * @param page 分页参数
     * @return 品牌分页列表
     */
    IPage<DroneBrand> getBrandList(Page<DroneBrand> page);
    
    /**
     * 根据ID获取品牌详情
     * @param id 品牌ID
     * @return 品牌详情
     */
    DroneBrand getBrandById(Long id);
    
    /**
     * 根据品牌名称获取品牌详情
     * @param name 品牌名称
     * @return 品牌详情
     */
    DroneBrand getBrandByName(String name);
}