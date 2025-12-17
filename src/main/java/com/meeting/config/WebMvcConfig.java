package com.meeting.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    @Value("${file.upload.path}")
    private String uploadPath;

    @Value("${file.upload.access-path}")
    private String accessPath;

    /**
     * 配置静态资源访问
     */
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // 将文件上传路径映射为静态资源访问路径
        // 去掉accessPath开头的斜杠，确保映射正确
        String handlerPath = accessPath.startsWith("/") ? accessPath.substring(1) : accessPath;
        registry.addResourceHandler(handlerPath + "/**")
                .addResourceLocations("file:" + uploadPath + "/");
    }
}