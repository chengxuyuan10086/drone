package com.yukong.dronemarketingservice.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.yukong.dronemarketingservice.pojo.entity.DroneVideo;
import com.yukong.dronemarketingservice.service.MarketingService;
import com.yukong.dronemarketingservice.service.VideoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class VideoServiceImpl implements VideoService {
    
    @Autowired
    private MarketingService marketingService;
    
    @Override
    public List<DroneVideo> getRecommendedVideos(Integer page, Integer size) {
        // 使用MarketingService中的实现来获取推荐视频
        IPage<DroneVideo> videoPage = marketingService.getRecommendedVideos(page, size);
        return videoPage.getRecords();
    }

    @Override
    public DroneVideo save(DroneVideo video) {
        // 使用MarketingService中的实现来保存视频
        if (video.getId() == null) {
            // 新增视频
            marketingService.addVideo(video);
        } else {
            // 更新视频
            marketingService.updateVideo(video);
        }
        return video;
    }

    @Override
    public boolean updateViewCount(Long videoId) {
        return marketingService.updateVideoViewCount(videoId);
    }
}