package com.bookmanage;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 图书管理系统启动类
 *
 * @author bookmanage
 */
@SpringBootApplication
@MapperScan("com.bookmanage.mapper")  // 扫描 Mapper 接口所在包
public class BookManageApplication {

    public static void main(String[] args) {
        SpringApplication.run(BookManageApplication.class, args);
        System.out.println("========== 图书管理系统启动成功 ==========");
    }

}
