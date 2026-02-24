package com.yukong.dronemedialibraryservice.config;

import com.yukong.dronemedialibraryservice.util.MigrationUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

import javax.annotation.PostConstruct;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

/**
 * 启动配置类，用于创建必要的目录结构
 */
@Configuration
public class StartupConfig {

    @Value("${media.upload.path:./uploads}")
    private String uploadPath;
    
    @Autowired
    private MigrationUtil migrationUtil;

    @PostConstruct
    public void createUploadDirectories() {
        try {
            // 创建上传根目录
            Path rootDir = Paths.get(uploadPath);
            if (!Files.exists(rootDir)) {
                Files.createDirectories(rootDir);
                System.out.println("创建上传根目录: " + rootDir.toAbsolutePath());
            }

            // 创建图片子目录
            Path imagesDir = Paths.get(uploadPath + "/images");
            if (!Files.exists(imagesDir)) {
                Files.createDirectories(imagesDir);
                System.out.println("创建图片上传目录: " + imagesDir.toAbsolutePath());
            }

            // 创建视频子目录
            Path videosDir = Paths.get(uploadPath + "/videos");
            if (!Files.exists(videosDir)) {
                Files.createDirectories(videosDir);
                System.out.println("创建视频上传目录: " + videosDir.toAbsolutePath());
            }

            // 创建通用媒体目录
            Path mediaDir = Paths.get(uploadPath + "/media");
            if (!Files.exists(mediaDir)) {
                Files.createDirectories(mediaDir);
                System.out.println("创建媒体上传目录: " + mediaDir.toAbsolutePath());
            }

            System.out.println("上传目录结构初始化完成");
            
            // 执行文件迁移
            migrationUtil.migrateExistingFiles();
            
        } catch (IOException e) {
            System.err.println("创建上传目录失败: " + e.getMessage());
            e.printStackTrace();
        }
    }
}