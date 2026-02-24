package com.yukong.dronemedialibraryservice.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.ViewControllerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebConfig implements WebMvcConfigurer {
    
    @Value("${media.upload.path:./uploads}")
    private String uploadPath;
    
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // 将/images/**路径映射到配置的上传路径下的images目录
        registry.addResourceHandler("/images/**")
                .addResourceLocations("file:" + uploadPath + "/images/");
                
        // 将/videos/**路径映射到配置的上传路径下的videos目录
        registry.addResourceHandler("/videos/**")
                .addResourceLocations("file:" + uploadPath + "/videos/");
        
        // 保留原有的媒体路径映射
        registry.addResourceHandler("/media/**")
                .addResourceLocations("file:" + uploadPath + "/");
                
        // 静态资源处理
        registry.addResourceHandler("/**")
                .addResourceLocations("classpath:/static/");
    }
    
    @Override
    public void addViewControllers(ViewControllerRegistry registry) {
        // 将根路径映射到index.html
        registry.addViewController("/").setViewName("forward:/index.html");
    }
}