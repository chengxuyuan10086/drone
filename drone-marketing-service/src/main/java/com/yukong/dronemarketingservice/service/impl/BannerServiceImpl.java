package com.yukong.dronemarketingservice.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yukong.dronemarketingservice.mapper.DroneBannerMapper;
import com.yukong.dronemarketingservice.pojo.entity.DroneBanner;
import com.yukong.dronemarketingservice.service.BannerService;
import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

@Service
public class BannerServiceImpl extends ServiceImpl<DroneBannerMapper, DroneBanner> implements BannerService {
    
    @Override
    public List<DroneBanner> getActiveBanners() {
        QueryWrapper<DroneBanner> queryWrapper = new QueryWrapper<>();
        queryWrapper.eq("is_active", 1); // 1表示启用
        // 时间条件更宽松，只要开始时间不为空且未过期即可
        queryWrapper.and(wrapper -> 
            wrapper.isNull("start_time").or().le("start_time", new Date())
        );
        queryWrapper.and(wrapper -> 
            wrapper.isNull("end_time").or().ge("end_time", new Date())
        );
        queryWrapper.orderByAsc("sort");
        
        List<DroneBanner> banners = this.list(queryWrapper);
        System.out.println("查询到的活跃轮播图数量: " + banners.size());
        return banners;
    }
    
    @Override
    public DroneBanner save(DroneBanner banner) {
        if (banner.getCreateTime() == null) {
            banner.setCreateTime(new Date());
        }
        banner.setUpdateTime(new Date());
        this.save(banner);
        return banner;
    }
}