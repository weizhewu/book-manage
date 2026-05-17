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
 * 借阅记录实体类
 * 对应数据库表：borrow_record
 * 用于存储用户的图书借阅记录，包括借阅时间、应还时间、归还时间等
 *
 * @author bookmanage
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@TableName("borrow_record")
public class BorrowRecord {

    /**
     * 借阅记录ID，主键，自增
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 借阅用户ID，关联 user 表
     */
    private Long userId;

    /**
     * 借阅图书ID，关联 book 表
     */
    private Long bookId;

    /**
     * 借阅时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime borrowTime;

    /**
     * 应归还时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime dueTime;

    /**
     * 实际归还时间（未归还时为null）
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime returnTime;

    /**
     * 借阅状态：0-借阅中，1-已归还，2-已逾期
     */
    private Integer status;

    /**
     * 备注信息
     */
    private String remark;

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
     * 借阅用户姓名（非数据库字段，用于前端展示）
     */
    @TableField(exist = false)
    private String userName;

    /**
     * 借阅图书名称（非数据库字段，用于前端展示）
     */
    @TableField(exist = false)
    private String bookName;
}
