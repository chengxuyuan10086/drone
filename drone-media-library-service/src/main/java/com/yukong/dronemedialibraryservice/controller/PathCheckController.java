package com.yukong.dronemedialibraryservice.controller;


import com.yukong.dronemedialibraryservice.util.PathCheckUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

/**
 * 路径自检控制器
 * 用于排查静态资源访问问题
 */
@RestController
@RequestMapping("/path-check")
public class PathCheckController {

    @Autowired
    private PathCheckUtil pathCheckUtil;

    /**
     * 检查指定图片文件是否存在
     * 访问示例: http://localhost:8085/path-check/image?fileName=10.png
     */
    @GetMapping("/image")
    public String checkImageFile(@RequestParam String fileName) {
        return pathCheckUtil.checkFileExists(fileName, true);
    }

    /**
     * 检查指定视频文件是否存在
     * 访问示例: http://localhost:8085/path-check/video?fileName=demo.mp4
     */
    @GetMapping("/video")
    public String checkVideoFile(@RequestParam String fileName) {
        return pathCheckUtil.checkFileExists(fileName, false);
    }

    /**
     * 获取当前服务的核心路径信息
     * 访问示例: http://localhost:8085/path-check/info
     */
    @GetMapping("/info")
    public String getPathInfo() {
        String workDir = System.getProperty("user.dir");
        return "当前工作目录: " + workDir + "\n" +
                "配置上传根路径: " + pathCheckUtil.uploadRootPath;
    }
}