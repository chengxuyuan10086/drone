package com.yukong.dronemedialibraryservice.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import java.time.LocalDateTime;

@TableName("drone_media_library")
public class MediaLibrary {
    @TableId(type = IdType.AUTO)
    private Long id;
    private String fileName;
    private String fileUrl;
    private Integer fileType;
    private Integer fileSize;
    private String category;
    private Long uploaderId;
    private LocalDateTime createTime;

    // Constructors
    public MediaLibrary() {}

    public MediaLibrary(Long id, String fileName, String fileUrl, Integer fileType, 
                       Integer fileSize, String category, Long uploaderId, LocalDateTime createTime) {
        this.id = id;
        this.fileName = fileName;
        this.fileUrl = fileUrl;
        this.fileType = fileType;
        this.fileSize = fileSize;
        this.category = category;
        this.uploaderId = uploaderId;
        this.createTime = createTime;
    }

    // Getters and Setters
    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getFileName() {
        return fileName;
    }

    public void setFileName(String fileName) {
        this.fileName = fileName;
    }

    public String getFileUrl() {
        return fileUrl;
    }

    public void setFileUrl(String fileUrl) {
        this.fileUrl = fileUrl;
    }

    public Integer getFileType() {
        return fileType;
    }

    public void setFileType(Integer fileType) {
        this.fileType = fileType;
    }

    public Integer getFileSize() {
        return fileSize;
    }

    public void setFileSize(Integer fileSize) {
        this.fileSize = fileSize;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public Long getUploaderId() {
        return uploaderId;
    }

    public void setUploaderId(Long uploaderId) {
        this.uploaderId = uploaderId;
    }

    public LocalDateTime getCreateTime() {
        return createTime;
    }

    public void setCreateTime(LocalDateTime createTime) {
        this.createTime = createTime;
    }

    @Override
    public String toString() {
        return "MediaLibrary{" +
                "id=" + id +
                ", fileName='" + fileName + '\'' +
                ", fileUrl='" + fileUrl + '\'' +
                ", fileType=" + fileType +
                ", fileSize=" + fileSize +
                ", category='" + category + '\'' +
                ", uploaderId=" + uploaderId +
                ", createTime=" + createTime +
                '}';
    }
}