package com.artmuseum.common.config;

import com.artmuseum.common.interceptor.AuthInterceptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

import java.io.File;

/**
 * Web MVC配置
 */
@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    @Value("${file.upload-path}")
    private String uploadPath;

    @Autowired
    private AuthInterceptor authInterceptor;

    /**
     * 配置静态资源映射
     */
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        // 获取项目根目录的绝对路径
        String projectPath = System.getProperty("user.dir");
        // 如果当前目录已经是 art-museum-backend，就不再添加
        String absoluteUploadPath;
        if (projectPath.endsWith("art-museum-backend")) {
            absoluteUploadPath = projectPath + File.separator + uploadPath;
        } else {
            absoluteUploadPath = projectPath + File.separator + "art-museum-backend" + File.separator + uploadPath;
        }
        
        // 映射上传文件目录（确保路径以 file: 开头，以 / 结尾）
        String resourceLocation = "file:" + absoluteUploadPath;
        if (!resourceLocation.endsWith(File.separator)) {
            resourceLocation += File.separator;
        }
        
        registry.addResourceHandler("/uploads/**")
                .addResourceLocations(resourceLocation);
    }

    /**
     * 配置拦截器
     */
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(authInterceptor)
                .addPathPatterns("/api/**")
                .excludePathPatterns(
                        "/api/auth/login",
                        "/api/auth/register",
                        "/api/portal/**"
                );
    }
}
