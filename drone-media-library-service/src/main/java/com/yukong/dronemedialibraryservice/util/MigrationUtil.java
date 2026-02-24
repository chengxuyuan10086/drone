package com.yukong.dronemedialibraryservice.util;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;

/**
 * 数据迁移工具类，用于将现有文件移动到正确的目录结构中
 */
@Component
public class MigrationUtil {

    @Value("${media.upload.path:./uploads}")
    private String uploadPath;

    @PostConstruct
    public void migrateExistingFiles() {
        System.out.println("开始迁移现有文件到正确的目录结构...");
        
        try {
            // 确保目标目录存在
            Path imagesDir = Paths.get(uploadPath + "/images/");
            Path videosDir = Paths.get(uploadPath + "/videos/");
            Path mediaDir = Paths.get(uploadPath + "/media/");
            
            Files.createDirectories(imagesDir);
            Files.createDirectories(videosDir);
            Files.createDirectories(mediaDir);
            
            // 获取根上传目录中的所有文件
            Path rootDir = Paths.get(uploadPath);
            if (Files.exists(rootDir) && Files.isDirectory(rootDir)) {
                Files.list(rootDir)
                    .filter(Files::isRegularFile) // 只处理文件，不处理子目录
                    .forEach(file -> {
                        try {
                            String fileName = file.getFileName().toString().toLowerCase();
                            
                            // 根据文件扩展名判断类型并移动到相应目录
                            if (isImageFile(fileName)) {
                                Path targetPath = imagesDir.resolve(file.getFileName());
                                Files.move(file, targetPath, StandardCopyOption.REPLACE_EXISTING);
                                System.out.println("移动图片文件: " + file.getFileName() + " -> /images/");
                            } else if (isVideoFile(fileName)) {
                                Path targetPath = videosDir.resolve(file.getFileName());
                                Files.move(file, targetPath, StandardCopyOption.REPLACE_EXISTING);
                                System.out.println("移动视频文件: " + file.getFileName() + " -> /videos/");
                            } else {
                                // 其他文件移动到 media 目录
                                Path targetPath = mediaDir.resolve(file.getFileName());
                                Files.move(file, targetPath, StandardCopyOption.REPLACE_EXISTING);
                                System.out.println("移动其他文件: " + file.getFileName() + " -> /media/");
                            }
                        } catch (IOException e) {
                            System.err.println("移动文件失败 " + file.getFileName() + ": " + e.getMessage());
                        }
                    });
            }
            
            System.out.println("文件迁移完成！");
        } catch (IOException e) {
            System.err.println("文件迁移过程中发生错误: " + e.getMessage());
            e.printStackTrace();
        }
    }

    /**
     * 检查是否为图片文件
     */
    private boolean isImageFile(String fileName) {
        return fileName.matches(".*\\.(jpg|jpeg|png|gif|bmp|webp)$");
    }

    /**
     * 检查是否为视频文件
     */
    private boolean isVideoFile(String fileName) {
        return fileName.matches(".*\\.(mp4|avi|mov|wmv|flv|mkv|webm)$");
    }
}