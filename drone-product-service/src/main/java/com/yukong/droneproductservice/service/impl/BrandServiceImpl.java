package com.yukong.droneproductservice.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yukong.droneproductservice.mapper.DroneBrandMapper;
import com.yukong.droneproductservice.pojo.entity.DroneBrand;
import com.yukong.droneproductservice.service.BrandService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class BrandServiceImpl extends ServiceImpl<DroneBrandMapper, DroneBrand> implements BrandService {
    
    @Autowired
    private DroneBrandMapper droneBrandMapper;
    
    @Override
    public IPage<DroneBrand> getBrandList(Page<DroneBrand> page) {
        QueryWrapper<DroneBrand> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("is_enabled", 1);
        return droneBrandMapper.selectPage(page, queryWrapper);
    }
    
    @Override
    public DroneBrand getBrandById(Long id) {
        return droneBrandMapper.selectById(id);
    }
    
    @Override
    public DroneBrand getBrandByName(String name) {
        QueryWrapper<DroneBrand> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("name", name).eq("is_enabled", 1);
        return droneBrandMapper.selectOne(queryWrapper);
    }
}