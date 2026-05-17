package com.bookmanage.config;

import com.bookmanage.interceptor.JwtInterceptor;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.context.annotation.Configuration;
import org.springframework.web.servlet.config.annotation.InterceptorRegistry;
import org.springframework.web.servlet.config.annotation.WebMvcConfigurer;

/**
 * Web MVC配置类
 * <p>
 * 注册JWT拦截器，并配置拦截路径和排除路径。
 * 默认拦截所有以/api/开头的请求，对登录注册等公开接口进行排除。
 * </p>
 *
 * <p>
 * 排除路径说明：
 * <ul>
 *     <li>/api/auth/** - 管理员登录相关接口</li>
 *     <li>/api/user/auth/** - 用户登录注册相关接口</li>
 *     <li>Swagger/Knife4j文档相关路径</li>
 *     <li>静态资源路径</li>
 * </ul>
 * </p>
 */
@Configuration
public class WebMvcConfig implements WebMvcConfigurer {

    /**
     * 注入JWT拦截器
     */
    @Autowired
    private JwtInterceptor jwtInterceptor;

    /**
     * 注册拦截器并配置拦截规则
     *
     * @param registry 拦截器注册器
     */
    @Override
    public void addInterceptors(InterceptorRegistry registry) {
        registry.addInterceptor(jwtInterceptor)
                // 拦截所有以/api/开头的请求
                .addPathPatterns("/api/**")
                // 排除不需要token验证的路径
                .excludePathPatterns(
                        // ====== 登录注册相关接口（无需token） ======
                        "/api/auth/admin/login",
                        "/api/auth/user/login",
                        "/api/auth/user/register",
                        "/api/user/auth/**",     // 用户登录、注册接口（兼容旧路径）

                        // ====== Swagger/Knife4j API文档相关路径 ======
                        "/swagger-resources/**", // Swagger资源
                        "/swagger-ui/**",        // Swagger UI页面
                        "/v2/api-docs",          // Swagger API文档数据
                        "/v3/api-docs/**",       // Swagger V3 API文档
                        "/doc.html",             // Knife4j文档页面
                        "/webjars/**",           // Swagger/Knife4j静态资源

                        // ====== 静态资源 ======
                        "/static/**",            // 静态文件
                        "/favicon.ico"           // 网站图标
                );
    }
}
