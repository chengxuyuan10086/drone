package com.yukong.dronemarketingservice.service;

import com.yukong.dronemarketingservice.pojo.entity.DroneVideo;
import java.util.List;

public interface VideoService {
    List<DroneVideo> getRecommendedVideos(Integer page, Integer size);
    DroneVideo save(DroneVideo video);
    boolean updateViewCount(Long videoId);
}