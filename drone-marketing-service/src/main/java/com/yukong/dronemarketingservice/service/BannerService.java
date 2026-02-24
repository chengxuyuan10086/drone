package com.yukong.dronemarketingservice.service;

import com.yukong.dronemarketingservice.pojo.entity.DroneBanner;
import java.util.List;

public interface BannerService {
    List<DroneBanner> getActiveBanners();
    DroneBanner save(DroneBanner banner);
}