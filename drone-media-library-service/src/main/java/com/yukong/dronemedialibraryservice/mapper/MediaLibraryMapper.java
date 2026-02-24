package com.yukong.dronemedialibraryservice.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.yukong.dronemedialibraryservice.entity.MediaLibrary;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Select;

import java.util.List;

@Mapper
public interface MediaLibraryMapper extends BaseMapper<MediaLibrary> {
    
    /**
     * 根据分类查找素材
     * @param category 分类
     * @return 素材列表
     */
    @Select("SELECT * FROM drone_media_library WHERE category = #{category}")
    List<MediaLibrary> findByCategory(String category);
    
    /**
     * 根据文件类型查找素材
     * @param fileType 文件类型
     * @return 素材列表
     */
    @Select("SELECT * FROM drone_media_library WHERE file_type = #{fileType}")
    List<MediaLibrary> findByFileType(Integer fileType);
    
    /**
     * 根据分类和文件类型查找素材
     * @param category 分类
     * @param fileType 文件类型
     * @return 素材列表
     */
    @Select("SELECT * FROM drone_media_library WHERE category = #{category} AND file_type = #{fileType}")
    List<MediaLibrary> findByCategoryAndFileType(String category, Integer fileType);
    
    /**
     * 根据文件名模糊查询
     * @param fileName 文件名
     * @return 素材列表
     */
    @Select("SELECT * FROM drone_media_library WHERE file_name LIKE CONCAT('%',#{fileName},'%')")
    List<MediaLibrary> findByFileNameContaining(String fileName);
}