package com.yukong.dronemedialibraryservice.controller;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

/**
 * 媒体资源控制器，用于提供静态资源（图片、视频等）
 */
@RestController
@RequestMapping
public class MediaResourceController {

    @Value("${media.upload.path:./uploads}")
    private String uploadPath;

    /**
     * 获取图片资源
     */
    @GetMapping("/images/{filename:.+}")
    public ResponseEntity<Resource> getImage(@PathVariable String filename) throws IOException {
        Path imagePath = Path.of(uploadPath, "images", filename);
        File imageFile = imagePath.toFile();
        
        if (!imageFile.exists() || !imageFile.isFile()) {
            return ResponseEntity.notFound().build();
        }

        Resource resource = new FileSystemResource(imageFile);
        String contentType = Files.probeContentType(imagePath);
        
        if (contentType == null) {
            contentType = "application/octet-stream";
        }

        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(contentType))
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + filename + "\"")
                .body(resource);
    }

    /**
     * 获取视频资源
     */
    @GetMapping("/videos/{filename:.+}")
    public ResponseEntity<Resource> getVideo(@PathVariable String filename) throws IOException {
        Path videoPath = Path.of(uploadPath, "videos", filename);
        File videoFile = videoPath.toFile();
        
        if (!videoFile.exists() || !videoFile.isFile()) {
            return ResponseEntity.notFound().build();
        }

        Resource resource = new FileSystemResource(videoFile);
        String contentType = Files.probeContentType(videoPath);
        
        if (contentType == null) {
            contentType = "video/mp4"; // 默认视频类型
        }

        return ResponseEntity.ok()
                .contentType(MediaType.parseMediaType(contentType))
                .header(HttpHeaders.CONTENT_DISPOSITION, "inline; filename=\"" + filename + "\"")
                .body(resource);
    }
}