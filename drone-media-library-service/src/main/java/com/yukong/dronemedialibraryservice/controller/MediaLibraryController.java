package com.yukong.dronemedialibraryservice.controller;

import com.yukong.dronecommon.dto.ApiResponse;
import com.yukong.dronemedialibraryservice.entity.MediaLibrary;
import com.yukong.dronemedialibraryservice.service.MediaLibraryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.util.List;

@RestController
@RequestMapping("/media-library")
public class MediaLibraryController {

    @Autowired
    private MediaLibraryService mediaLibraryService;

    @PostMapping("/upload")
    public ResponseEntity<ApiResponse<MediaLibrary>> uploadFile(@RequestParam("file") MultipartFile file,
            @RequestParam(value = "category", required = false, defaultValue = "default") String category,
            @RequestParam(value = "uploaderId", required = false, defaultValue = "0") Long uploaderId) {
        if (file.isEmpty()) {
            return ResponseEntity.ok(ApiResponse.error("文件不能为空"));
        }
        MediaLibrary media = mediaLibraryService.uploadFile(file, category, uploaderId);
        if (media != null) {
            return ResponseEntity.ok(ApiResponse.success(media));
        }
        return ResponseEntity.ok(ApiResponse.error("文件上传失败"));
    }

    @PostMapping("/upload/batch")
    public ResponseEntity<ApiResponse<List<MediaLibrary>>> uploadFiles(@RequestParam("files") MultipartFile[] files,
            @RequestParam(value = "category", required = false, defaultValue = "default") String category,
            @RequestParam(value = "uploaderId", required = false, defaultValue = "0") Long uploaderId) {
        if (files.length == 0) {
            return ResponseEntity.ok(ApiResponse.error("至少需要上传一个文件"));
        }
        List<MediaLibrary> medias = mediaLibraryService.uploadFiles(files, category, uploaderId);
        return ResponseEntity.ok(ApiResponse.success(medias));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<MediaLibrary>>> getAllMedia() {
        List<MediaLibrary> medias = mediaLibraryService.getAllMedia();
        return ResponseEntity.ok(ApiResponse.success(medias));
    }

    @GetMapping("/category/{category}")
    public ResponseEntity<ApiResponse<List<MediaLibrary>>> getMediaByCategory(@PathVariable String category) {
        List<MediaLibrary> medias = mediaLibraryService.getMediaByCategory(category);
        return ResponseEntity.ok(ApiResponse.success(medias));
    }

    @GetMapping("/type/{fileType}")
    public ResponseEntity<ApiResponse<List<MediaLibrary>>> getMediaByFileType(@PathVariable Integer fileType) {
        List<MediaLibrary> medias = mediaLibraryService.getMediaByFileType(fileType);
        return ResponseEntity.ok(ApiResponse.success(medias));
    }

    @GetMapping("/category/{category}/type/{fileType}")
    public ResponseEntity<ApiResponse<List<MediaLibrary>>> getMediaByCategoryAndType(@PathVariable String category, @PathVariable Integer fileType) {
        List<MediaLibrary> medias = mediaLibraryService.getMediaByCategoryAndFileType(category, fileType);
        return ResponseEntity.ok(ApiResponse.success(medias));
    }

    @GetMapping("/search")
    public ResponseEntity<ApiResponse<List<MediaLibrary>>> searchMedia(@RequestParam String fileName) {
        List<MediaLibrary> medias = mediaLibraryService.searchMediaByName(fileName);
        return ResponseEntity.ok(ApiResponse.success(medias));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<MediaLibrary>> getMediaById(@PathVariable Long id) {
        MediaLibrary media = mediaLibraryService.getMediaById(id);
        if (media != null) {
            return ResponseEntity.ok(ApiResponse.success(media));
        }
        return ResponseEntity.ok(ApiResponse.error("素材不存在"));
    }
}