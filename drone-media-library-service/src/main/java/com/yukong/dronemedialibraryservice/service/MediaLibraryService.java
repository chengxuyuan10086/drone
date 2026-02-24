package com.yukong.dronemedialibraryservice.service;

import com.yukong.dronemedialibraryservice.entity.MediaLibrary;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

public interface MediaLibraryService {
    
    /**
     * 上传文件
     * @param file 文件
     * @param category 分类
     * @param uploaderId 上传者ID
     * @return 保存的素材信息
     */
    MediaLibrary uploadFile(MultipartFile file, String category, Long uploaderId);
    
    /**
     * 批量上传文件
     * @param files 文件列表
     * @param category 分类
     * @param uploaderId 上传者ID
     * @return 保存的素材信息列表
     */
    List<MediaLibrary> uploadFiles(MultipartFile[] files, String category, Long uploaderId);
    
    /**
     * 根据ID获取素材
     * @param id 素材ID
     * @return 素材信息
     */
    MediaLibrary getMediaById(Long id);
    
    /**
     * 获取所有素材
     * @return 素材列表
     */
    List<MediaLibrary> getAllMedia();
    
    /**
     * 根据分类获取素材
     * @param category 分类
     * @return 素材列表
     */
    List<MediaLibrary> getMediaByCategory(String category);
    
    /**
     * 根据文件类型获取素材
     * @param fileType 文件类型
     * @return 素材列表
     */
    List<MediaLibrary> getMediaByFileType(Integer fileType);
    
    /**
     * 根据分类和文件类型获取素材
     * @param category 分类
     * @param fileType 文件类型
     * @return 素材列表
     */
    List<MediaLibrary> getMediaByCategoryAndFileType(String category, Integer fileType);
    
    /**
     * 根据分类和文件类型获取素材（别名方法）
     * @param category 分类
     * @param fileType 文件类型
     * @return 素材列表
     */
    List<MediaLibrary> getMediaByCategoryAndType(String category, Integer fileType);
    
    /**
     * 根据文件名搜索素材
     * @param fileName 文件名
     * @return 素材列表
     */
    List<MediaLibrary> searchMediaByName(String fileName);
    
    /**
     * 根据文件名搜索素材（别名方法）
     * @param fileName 文件名
     * @return 素材列表
     */
    List<MediaLibrary> searchMedia(String fileName);
    
    /**
     * 删除素材
     * @param id 素材ID
     */
    void deleteMedia(Long id);
}