package com.bookmanage.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 图书实体类
 * 对应数据库表：book
 * 用于存储图书的详细信息，包括书名、作者、ISBN等
 *
 * @author bookmanage
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@TableName("book")
public class Book {

    /**
     * 图书ID，主键，自增
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 所属分类ID，关联 book_category 表
     */
    private Long categoryId;

    /**
     * 书名
     */
    private String name;

    /**
     * 作者
     */
    private String author;

    /**
     * 出版社
     */
    private String publisher;

    /**
     * ISBN编号（国际标准书号）
     */
    private String isbn;

    /**
     * 封面图片地址
     */
    private String cover;

    /**
     * 图书简介
     */
    private String description;

    /**
     * 馆藏总数量
     */
    private Integer totalCount;

    /**
     * 当前可借数量
     */
    private Integer availableCount;

    /**
     * 图书状态：1-正常，0-下架
     */
    private Integer status;

    /**
     * 创建时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;

    /**
     * 更新时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updateTime;

    /**
     * 所属分类名称（非数据库字段，用于前端展示）
     */
    @TableField(exist = false)
    private String categoryName;
}
