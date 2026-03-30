package xyz.seeagain.seeagainbackend.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.ResourceHandlerRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import xyz.seeagain.seeagainbackend.common.properties.UploadProperties;
import xyz.seeagain.seeagainbackend.interceptor.JwtTokenAdminInterceptor;
import xyz.seeagain.seeagainbackend.interceptor.JwtTokenUserInterceptor;

/**
 * SpringMVC配置类
 * @author : seeagain
 */
@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Autowired
    JwtTokenAdminInterceptor jwtTokenAdminInterceptor;

    @Autowired
    JwtTokenUserInterceptor jwtTokenUserInterceptor;

    @Autowired
    private UploadProperties uploadProperties;

    /**
     * 拦截器配置
     * @param registry
     */
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        // 管理员端拦截器 - 拦截所有 /admin/** 路径
        registry.addInterceptor(jwtTokenAdminInterceptor)
                .addPathPatterns("/admin/**")
                .excludePathPatterns("/admin/admin/login");

        // 用户端拦截器 - 拦截所有 /user/** 路径
        registry.addInterceptor(jwtTokenUserInterceptor)
                .addPathPatterns("/user/**")
                .excludePathPatterns("/user/user/login", "/user/user/register");
    }

    /**
     * 跨域配置
     * @param registry
     */
    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry.addMapping("/**")
                .allowedOrigins("http://47.122.120.169")
                .allowedOrigins("http://localhost:8081")
                .allowedOrigins("http://localhost:5173")
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                .allowedHeaders("*")
                .allowCredentials(true);
    }

    /**
     * 静态资源映射 - 支持访问上传的图片文件
     * @param registry
     */
    @Override
    public void addResourceHandlers(ResourceHandlerRegistry registry) {
        String basePath = uploadProperties.getBasePath();
        String imagePath = uploadProperties.getImagePath();
        String resultPath = uploadProperties.getResultPath();

        registry.addResourceHandler(imagePath + "/**")
                .addResourceLocations("file:" + basePath + "/images/");
        registry.addResourceHandler(resultPath + "/**")
                .addResourceLocations("file:" + basePath + "/results/");

        WebMvcConfigurer.super.addResourceHandlers(registry);
    }
}