package com.bookmanage.config;

import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.CorsRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * 跨域配置类
 * <p>
 * 解决前后端分离架构下的跨域访问问题。
 * 前端Vue项目运行在不同端口上，浏览器的同源策略会阻止跨域请求，
 * 因此需要在后端配置CORS（跨域资源共享）以允许前端的请求。
 * </p>
 *
 * <p>
 * 本配置允许所有来源、所有HTTP方法、所有请求头的跨域请求，
 * 适用于开发阶段。生产环境建议限制允许的来源地址。
 * </p>
 */
@Configuration
public class CorsConfig implements WebMvcConfigurer {

    /**
     * 配置跨域映射规则
     *
     * @param registry 跨域注册器
     */
    @Override
    public void addCorsMappings(CorsRegistry registry) {
        registry
                // 对所有路径生效
                .addMapping("/**")
                // 允许所有来源（开发阶段使用，生产环境应指定具体域名）
                .allowedOriginPatterns("*")
                // 允许所有HTTP方法（GET、POST、PUT、DELETE等）
                .allowedMethods("GET", "POST", "PUT", "DELETE", "OPTIONS")
                // 允许所有请求头
                .allowedHeaders("*")
                // 允许携带Cookie等凭证信息
                .allowCredentials(true)
                // 预检请求的有效期，单位秒（3600秒 = 1小时）
                // 在有效期内，浏览器不需要再次发送预检请求
                .maxAge(3600);
    }
}
