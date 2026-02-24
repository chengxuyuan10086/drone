package com.yukong.dronemedialibraryservice;

import com.yukong.dronemedialibraryservice.entity.MediaLibrary;
import com.yukong.dronemedialibraryservice.mapper.MediaLibraryMapper;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.List;

@SpringBootTest
public class ServiceTest {
    
    @Autowired
    private MediaLibraryMapper mediaLibraryMapper;
    
    @Test
    public void testDatabaseConnection() {
        // 测试数据库连接和基本查询
        List<MediaLibrary> mediaList = mediaLibraryMapper.selectList(null);
        System.out.println("数据库中的素材数量: " + mediaList.size());
        
        // 打印前几条记录
        mediaList.stream().limit(5).forEach(media -> {
            System.out.println("素材ID: " + media.getId() + 
                             ", 文件名: " + media.getFileName() + 
                             ", 类型: " + media.getFileType());
        });
    }
}