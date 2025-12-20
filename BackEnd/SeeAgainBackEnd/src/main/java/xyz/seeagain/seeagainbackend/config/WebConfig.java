package xyz.seeagain.seeagainbackend.config;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;
import xyz.seeagain.seeagainbackend.interceptor.JwtTokenInterceptor;

/**
 * SpringMVC配置类
 * @author : seeagain
 */
@Configuration
public class WebConfig implements WebMvcConfigurer {

    @Autowired
    JwtTokenInterceptor jwtTokenInterceptor;

    /**
     * 拦截器配置
     * @param registry
     */
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(jwtTokenInterceptor).addPathPatterns("/**").excludePathPatterns(
                "wx/login"
        );     // 添加拦截器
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
                .allowedMethods("GET", "POST", "PUT", "DELETE")
                .allowedHeaders("*")
                .allowCredentials(true);
    }


}