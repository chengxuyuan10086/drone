package com.yukong.dronemedialibraryservice.util;

import com.yukong.dronemedialibraryservice.entity.MediaLibrary;
import com.yukong.dronemedialibraryservice.mapper.MediaLibraryMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.util.UUID;

@Component
public class FileImportUtil {
    
    @Autowired
    private MediaLibraryMapper mediaLibraryMapper;
    
    @Value("${media.upload.path:/uploads}")
    private String uploadPath;
    
    @Value("${media.url.prefix:http://localhost:8080/media}")
    private String urlPrefix;
    
    /**
     * 从指定文件夹导入所有文件
     * @param folderPath 文件夹路径
     * @param category 分类
     * @param uploaderId 上传者ID
     * @return 导入的文件数量
     */
    public int importFilesFromFolder(String folderPath, String category, Long uploaderId) {
        File folder = new File(folderPath);
        if (!folder.exists() || !folder.isDirectory()) {
            throw new RuntimeException("指定路径不存在或不是文件夹: " + folderPath);
        }
        
        File[] files = folder.listFiles();
        if (files == null) {
            return 0;
        }
        
        int importedCount = 0;
        for (File file : files) {
            if (file.isFile()) {
                try {
                    importSingleFile(file, category, uploaderId);
                    importedCount++;
                } catch (Exception e) {
                    System.err.println("导入文件失败: " + file.getName() + ", 错误: " + e.getMessage());
                }
            }
        }
        
        return importedCount;
    }
    
    /**
     * 导入单个文件
     * @param file 文件
     * @param category 分类
     * @param uploaderId 上传者ID
     */
    private void importSingleFile(File file, String category, Long uploaderId) throws IOException {
        // 创建上传目录
        Path uploadDir = Paths.get(uploadPath);
        if (!Files.exists(uploadDir)) {
            Files.createDirectories(uploadDir);
        }
        
        // 获取文件扩展名
        String fileName = file.getName();
        String extension = "";
        if (fileName.contains(".")) {
            extension = fileName.substring(fileName.lastIndexOf("."));
        }
        
        // 生成唯一文件名
        String uniqueFilename = UUID.randomUUID().toString() + extension;
        
        // 复制文件到上传目录
        Path sourcePath = file.toPath();
        Path targetPath = uploadDir.resolve(uniqueFilename);
        Files.copy(sourcePath, targetPath, StandardCopyOption.REPLACE_EXISTING);
        
        // 创建素材记录
        MediaLibrary media = new MediaLibrary();
        media.setFileName(fileName);
        media.setFileUrl(urlPrefix + "/" + uniqueFilename);
        media.setFileType(getFileType(extension));
        media.setFileSize((int) (file.length() / 1024)); // 以KB为单位
        media.setCategory(category);
        media.setUploaderId(uploaderId);
        media.setCreateTime(LocalDateTime.now());
        
        // 保存到数据库
        mediaLibraryMapper.insert(media);
    }
    
    /**
     * 根据文件扩展名判断文件类型
     * @param extension 文件扩展名
     * @return 文件类型 1:图片 2:视频 3:文档
     */
    private Integer getFileType(String extension) {
        if (extension == null || extension.isEmpty()) {
            return 3; // 默认文档类型
        }
        
        // 图片类型
        if (extension.matches("(?i)\\.(jpg|jpeg|png|gif|bmp|webp)$")) {
            return 1;
        }
        
        // 视频类型
        if (extension.matches("(?i)\\.(mp4|avi|mov|wmv|flv|mkv)$")) {
            return 2;
        }
        
        // 文档类型
        return 3;
    }
}