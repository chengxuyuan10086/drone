package com.yukong.dronemedialibraryservice.util;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.annotation.PostConstruct;
import java.io.File;

/**
 * 相对路径自检工具类
 * 用于排查静态资源路径问题
 */
@Component
public class PathCheckUtil {

    // 读取配置文件中的上传根路径
    @Value("${media.upload.path:./uploads}")
    public String uploadRootPath;

    // 图片子路径（和WebConfig保持一致）
    private static final String IMAGE_SUB_PATH = "/images/";
    private static final String VIDEO_SUB_PATH = "/videos/";

    /**
     * 项目启动时自动执行，打印路径信息
     */
    @PostConstruct
    public void initPathCheck() {
        System.out.println("\n========== 相对路径自检开始 ==========");

        // 1. 打印当前工作目录
        String workDir = System.getProperty("user.dir");
        System.out.println("1. 当前服务工作目录: " + workDir);

        // 2. 打印配置的上传根路径（相对路径）
        System.out.println("2. 配置的上传根路径: " + uploadRootPath);

        // 3. 拼接完整的图片/视频路径
        String imageFullPath = uploadRootPath + IMAGE_SUB_PATH;
        String videoFullPath = uploadRootPath + VIDEO_SUB_PATH;
        System.out.println("3. 图片完整相对路径: " + imageFullPath);
        System.out.println("4. 视频完整相对路径: " + videoFullPath);

        // 4. 检查目录是否存在
        File imageDir = new File(imageFullPath);
        File videoDir = new File(videoFullPath);
        System.out.println("5. 图片目录是否存在: " + (imageDir.exists() ? "✅ 存在" : "❌ 不存在"));
        System.out.println("6. 视频目录是否存在: " + (videoDir.exists() ? "✅ 存在" : "❌ 不存在"));

        // 5. 打印目录绝对路径（关键！）
        System.out.println("7. 图片目录绝对路径: " + imageDir.getAbsolutePath());
        System.out.println("8. 视频目录绝对路径: " + videoDir.getAbsolutePath());

        System.out.println("========== 相对路径自检结束 ==========\n");
    }

    /**
     * 检查指定文件是否存在
     * @param fileName 文件名（如 10.png）
     * @param isImage 是否为图片文件（true=图片目录，false=视频目录）
     * @return 文件检查结果
     */
    public String checkFileExists(String fileName, boolean isImage) {
        String subPath = isImage ? IMAGE_SUB_PATH : VIDEO_SUB_PATH;
        String filePath = uploadRootPath + subPath + fileName;
        File file = new File(filePath);

        StringBuilder result = new StringBuilder();
        result.append("【文件检查结果】\n");
        result.append("文件名: ").append(fileName).append("\n");
        result.append("相对路径: ").append(filePath).append("\n");
        result.append("绝对路径: ").append(file.getAbsolutePath()).append("\n");
        result.append("是否存在: ").append(file.exists() ? "✅ 存在" : "❌ 不存在");

        return result.toString();
    }
}