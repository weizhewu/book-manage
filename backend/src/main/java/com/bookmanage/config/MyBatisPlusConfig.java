package com.bookmanage.config;

import com.baomidou.mybatisplus.annotation.DbType;
import com.baomidou.mybatisplus.extension.plugins.MybatisPlusInterceptor;
import com.baomidou.mybatisplus.extension.plugins.inner.PaginationInnerInterceptor;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * MyBatis-Plus配置类
 * <p>
 * 配置MyBatis-Plus的插件，主要包括分页插件。
 * MyBatis-Plus的分页功能需要配置分页拦截器才能正常工作，
 * 否则分页查询将无法自动添加LIMIT语句。
 * </p>
 */
@Configuration
public class MyBatisPlusConfig {

    /**
     * 注册MyBatis-Plus拦截器
     * <p>
     * 添加分页插件PaginationInnerInterceptor，指定数据库类型为MySQL。
     * 分页插件会自动识别分页参数，在SQL末尾添加LIMIT语句实现物理分页。
     * </p>
     *
     * @return MybatisPlusInterceptor拦截器实例
     */
    @Bean
    public MybatisPlusInterceptor mybatisPlusInterceptor() {
        MybatisPlusInterceptor interceptor = new MybatisPlusInterceptor();
        // 添加分页插件，指定数据库类型为MySQL
        // 不同数据库的分页语法不同，需要指定正确的数据库类型
        interceptor.addInnerInterceptor(new PaginationInnerInterceptor(DbType.MYSQL));
        return interceptor;
    }
}
