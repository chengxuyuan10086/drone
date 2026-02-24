package com.yukong.dronemedialibraryservice.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.yukong.dronecommon.exception.BusinessException;
import com.yukong.dronemedialibraryservice.entity.MediaLibrary;
import com.yukong.dronemedialibraryservice.mapper.MediaLibraryMapper;
import com.yukong.dronemedialibraryservice.service.MediaLibraryService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Service
public class MediaLibraryServiceImpl extends ServiceImpl<MediaLibraryMapper, MediaLibrary> implements MediaLibraryService {
    
    @Autowired
    private MediaLibraryMapper mediaLibraryMapper;
    
    // 从配置文件读取上传路径
    @Value("${media.upload.path:./uploads}")
    private String uploadPath;
    
    // 从配置文件读取访问URL前缀
    @Value("${media.url.prefix:http://localhost:8706/media}")
    private String urlPrefix;
    
    @Override
    public MediaLibrary uploadFile(MultipartFile file, String category, Long uploaderId) {
        try {
            // 根据文件类型确定子目录
            String extension = "";
            if (file.getOriginalFilename() != null && file.getOriginalFilename().contains(".")) {
                extension = file.getOriginalFilename().substring(file.getOriginalFilename().lastIndexOf(".")).toLowerCase();
            }
            Integer fileType = getFileType(extension);
            
            String subDirectory = "/images/";
            if (fileType == 2) { // 视频
                subDirectory = "/videos/";
            }
            
            // 创建上传目录（包括子目录）
            Path uploadDir = Paths.get(uploadPath + subDirectory);
            if (!Files.exists(uploadDir)) {
                Files.createDirectories(uploadDir);
            }
            
            // 生成唯一文件名
            String originalFilename = file.getOriginalFilename();
            if (originalFilename == null) {
                throw new BusinessException("文件名不能为空");
            }
            if (originalFilename.contains("..")) {
                originalFilename = originalFilename.replace("..", "");
            }
            if (originalFilename.contains("/")) {
                originalFilename = originalFilename.substring(originalFilename.lastIndexOf("/") + 1);
            }
            if (originalFilename.contains("\\")) {
                originalFilename = originalFilename.substring(originalFilename.lastIndexOf("\\") + 1);
            }
            String uniqueFilename = UUID.randomUUID().toString() + extension;
            
            // 保存文件到服务器的子目录中
            Path filePath = uploadDir.resolve(uniqueFilename);
            Files.copy(file.getInputStream(), filePath, StandardCopyOption.REPLACE_EXISTING);
            
            // 创建素材记录，文件URL应该与前端期望的路径一致
            MediaLibrary media = new MediaLibrary();
            media.setFileName(originalFilename);
            // 设置文件URL为相对于/images或/videos的路径，这样前端可以直接访问
            media.setFileUrl(subDirectory + uniqueFilename);
            media.setFileType(fileType);
            media.setFileSize((int) (file.getSize() / 1024)); // 以KB为单位
            media.setCategory(category);
            media.setUploaderId(uploaderId);
            media.setCreateTime(LocalDateTime.now());
            
            // 保存到数据库
            mediaLibraryMapper.insert(media);
            return media;
        } catch (IOException e) {
            throw new BusinessException("文件上传失败: " + e.getMessage());
        }
    }
    
    @Override
    public List<MediaLibrary> uploadFiles(MultipartFile[] files, String category, Long uploaderId) {
        List<MediaLibrary> mediaList = new ArrayList<>();
        for (MultipartFile file : files) {
            mediaList.add(uploadFile(file, category, uploaderId));
        }
        return mediaList;
    }
    
    @Override
    public MediaLibrary getMediaById(Long id) {
        MediaLibrary media = mediaLibraryMapper.selectById(id);
        if (media != null) {
            // 修复旧数据的路径问题，确保路径格式正确
            media.setFileUrl(ensureCorrectPathFormat(media.getFileUrl()));
        }
        return media;
    }
    
    @Override
    public List<MediaLibrary> getAllMedia() {
        List<MediaLibrary> mediaList = mediaLibraryMapper.selectList(null);
        // 修复旧数据的路径问题
        for (MediaLibrary media : mediaList) {
            media.setFileUrl(ensureCorrectPathFormat(media.getFileUrl()));
        }
        return mediaList;
    }
    
    @Override
    public List<MediaLibrary> getMediaByCategory(String category) {
        List<MediaLibrary> mediaList = mediaLibraryMapper.findByCategory(category);
        // 修复旧数据的路径问题
        for (MediaLibrary media : mediaList) {
            media.setFileUrl(ensureCorrectPathFormat(media.getFileUrl()));
        }
        return mediaList;
    }
    
    @Override
    public List<MediaLibrary> getMediaByFileType(Integer fileType) {
        List<MediaLibrary> mediaList = mediaLibraryMapper.findByFileType(fileType);
        // 修复旧数据的路径问题
        for (MediaLibrary media : mediaList) {
            media.setFileUrl(ensureCorrectPathFormat(media.getFileUrl()));
        }
        return mediaList;
    }
    
    @Override
    public List<MediaLibrary> getMediaByCategoryAndFileType(String category, Integer fileType) {
        List<MediaLibrary> mediaList = mediaLibraryMapper.findByCategoryAndFileType(category, fileType);
        // 修复旧数据的路径问题
        for (MediaLibrary media : mediaList) {
            media.setFileUrl(ensureCorrectPathFormat(media.getFileUrl()));
        }
        return mediaList;
    }
    
    @Override
    public List<MediaLibrary> getMediaByCategoryAndType(String category, Integer fileType) {
        return getMediaByCategoryAndFileType(category, fileType);
    }
    
    @Override
    public List<MediaLibrary> searchMediaByName(String fileName) {
        List<MediaLibrary> mediaList = mediaLibraryMapper.findByFileNameContaining(fileName);
        // 修复旧数据的路径问题
        for (MediaLibrary media : mediaList) {
            media.setFileUrl(ensureCorrectPathFormat(media.getFileUrl()));
        }
        return mediaList;
    }
    
    @Override
    public void deleteMedia(Long id) {
        MediaLibrary media = mediaLibraryMapper.selectById(id);
        if (media != null) {
            // 尝试删除对应的物理文件
            try {
                String filePath = media.getFileUrl();
                if (filePath != null && !filePath.isEmpty()) {
                    // 如果路径以 /images/ 或 /videos/ 开头，则直接使用该路径
                    Path fileToDelete = null;
                    if (filePath.startsWith("/images/") || filePath.startsWith("/videos/")) {
                        fileToDelete = Paths.get(uploadPath + filePath);
                    } else {
                        // 为了兼容旧数据，尝试删除在根上传目录下的文件
                        fileToDelete = Paths.get(uploadPath + "/" + filePath);
                    }
                    
                    if (fileToDelete != null && Files.exists(fileToDelete)) {
                        Files.delete(fileToDelete);
                    }
                }
            } catch (IOException e) {
                System.err.println("删除文件失败: " + e.getMessage());
            }
        }
        // 删除数据库记录
        mediaLibraryMapper.deleteById(id);
    }
    
    /**
     * 确保文件路径格式正确
     * @param fileUrl 原始文件路径
     * @return 格式正确的文件路径
     */
    private String ensureCorrectPathFormat(String fileUrl) {
        if (fileUrl == null) {
            return null;
        }
        
        // 如果路径已经是以 /images/ 或 /videos/ 开头，检查文件是否存在
        if (fileUrl.startsWith("/images/") || fileUrl.startsWith("/videos/")) {
            Path expectedFile = Paths.get(uploadPath + fileUrl);
            if (Files.exists(expectedFile)) {
                return fileUrl; // 文件存在，直接返回
            }
        }
        
        // 检查文件扩展名来确定类型
        String lowerFileUrl = fileUrl.toLowerCase();
        if (isImageFile(lowerFileUrl)) {
            // 尝试在 /images/ 子目录下找到文件
            Path imageFile = Paths.get(uploadPath + "/images/" + getFileNameFromPath(fileUrl));
            if (Files.exists(imageFile)) {
                return "/images/" + getFileNameFromPath(fileUrl);
            }
            // 如果在子目录中找不到，尝试在根目录中查找
            Path rootFile = Paths.get(uploadPath + "/" + fileUrl);
            if (Files.exists(rootFile)) {
                // 将文件移动到正确的子目录
                return moveFileToCorrectDirectory(fileUrl, "/images/");
            }
        } else if (isVideoFile(lowerFileUrl)) {
            // 尝试在 /videos/ 子目录下找到文件
            Path videoFile = Paths.get(uploadPath + "/videos/" + getFileNameFromPath(fileUrl));
            if (Files.exists(videoFile)) {
                return "/videos/" + getFileNameFromPath(fileUrl);
            }
            // 如果在子目录中找不到，尝试在根目录中查找
            Path rootFile = Paths.get(uploadPath + "/" + fileUrl);
            if (Files.exists(rootFile)) {
                // 将文件移动到正确的子目录
                return moveFileToCorrectDirectory(fileUrl, "/videos/");
            }
        }
        
        // 如果文件路径已经正确格式化或无法处理，则返回原路径
        return fileUrl;
    }
    
    /**
     * 从路径中提取文件名
     */
    private String getFileNameFromPath(String path) {
        if (path == null) {
            return null;
        }
        int lastSeparatorIndex = path.lastIndexOf('/');
        if (lastSeparatorIndex >= 0) {
            return path.substring(lastSeparatorIndex + 1);
        }
        return path;
    }
    
    /**
     * 将文件移动到正确的目录
     */
    private String moveFileToCorrectDirectory(String originalPath, String targetPrefix) {
        try {
            String fileName = getFileNameFromPath(originalPath);
            if (fileName == null || fileName.isEmpty()) {
                return originalPath;
            }
            
            // 检查原始路径的文件是否存在（在根目录）
            Path originalFile = Paths.get(uploadPath + "/" + originalPath);
            if (!Files.exists(originalFile)) {
                // 如果原始路径不存在，尝试去掉可能的前缀后查找
                String pathWithoutPrefix = originalPath;
                if (originalPath.startsWith("/")) {
                    pathWithoutPrefix = originalPath.substring(1);
                }
                originalFile = Paths.get(uploadPath + "/" + pathWithoutPrefix);
            }
            
            if (Files.exists(originalFile)) {
                // 生成新的文件名以避免冲突
                String newFileName = fileName;
                Path targetDir = Paths.get(uploadPath + targetPrefix);
                Path targetFile = targetDir.resolve(newFileName);
                
                // 如果目标文件已存在，添加唯一标识
                int counter = 1;
                String nameWithoutExt = fileName.substring(0, fileName.lastIndexOf('.'));
                String extension = fileName.substring(fileName.lastIndexOf('.'));
                while (Files.exists(targetFile)) {
                    newFileName = nameWithoutExt + "_" + counter + extension;
                    targetFile = targetDir.resolve(newFileName);
                    counter++;
                }
                
                // 移动文件到新位置
                Files.createDirectories(targetFile.getParent());
                Files.move(originalFile, targetFile);
                
                return targetPrefix + newFileName;
            }
        } catch (IOException e) {
            System.err.println("移动文件失败: " + e.getMessage());
            // 如果移动失败，返回原始路径
        }
        
        return originalPath;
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
    
    /**
     * 根据文件扩展名判断文件类型
     * @param extension 文件扩展名
     * @return 文件类型 1:图片 2:视频 3:文档
     */
    private Integer getFileType(String extension) {
        if (extension == null) {
            return 3; // 默认文档类型
        }
        
        // 图片类型
        if (extension.matches("(?i)\\.(jpg|jpeg|png|gif|bmp|webp)$")) {
            return 1;
        }
        
        // 视频类型
        if (extension.matches("(?i)\\.(mp4|avi|mov|wmv|flv|mkv|webm)$")) {
            return 2;
        }
        
        // 文档类型
        return 3;
    }
    
    @Override
    public List<MediaLibrary> searchMedia(String fileName) {
        return searchMediaByName(fileName);
    }
}