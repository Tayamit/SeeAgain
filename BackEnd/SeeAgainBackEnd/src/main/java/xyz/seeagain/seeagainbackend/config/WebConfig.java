package xyz.seeagain.seeagainbackend.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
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
        registry.addMapping("/**") // 允许所有路径
                .allowedOrigins("http://47.122.120.169") // 前端地址
                .allowedOrigins("http://localhost:8081") // 前端地址
                .allowedOrigins("http://localhost:5173") // Vite 开发服务器
                .allowedMethods("GET", "POST", "PUT", "DELETE")
                .allowedHeaders("*")
                .allowCredentials(true);
    }


}