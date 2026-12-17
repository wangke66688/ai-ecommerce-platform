package org.example.dianshang.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

// 标记当前类是Spring的配置类，项目启动时自动加载里面的配置
@Configuration
// 跨域配置类，实现WebMvcConfigurer接口，用来自定义SpringMVC的相关配置
public class CorsConfig implements WebMvcConfigurer {
    // 重写WebMvcConfigurer接口中的跨域配置方法
    @Override
    public void addCorsMappings(CorsRegistry registry) {
        // 添加跨域映射规则，/** 代表对后端所有接口都生效
        registry.addMapping("/**")
                // 允许来自localhost任意端口的前端进行跨域访问（开发环境用）
                .allowedOriginPatterns("http://localhost:*","http://127.0.0.1:*")
                // 允许前端使用这些请求方式访问后端，OPTIONS是浏览器预检请求，必须加上
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                // 允许前端携带的请求头：Authorization放token，Content-Type标识请求体格式
                .allowedHeaders("Authorization", "Content-Type","token")
                // 允许前端携带凭证（Cookie、Authorization这类请求头），我们传token必须开启
                .allowCredentials(true)
                // 预检请求OPTIONS的缓存时长，单位秒。1小时内浏览器不用重复发送预检请求
                .maxAge(3600);
    }
}

