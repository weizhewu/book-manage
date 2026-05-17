package com.bookmanage.entity;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * 操作日志实体类
 * 对应数据库表：operation_log
 * 用于记录系统中用户和管理员的操作行为，便于审计和问题排查
 *
 * @author bookmanage
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
@TableName("operation_log")
public class OperationLog {

    /**
     * 日志ID，主键，自增
     */
    @TableId(type = IdType.AUTO)
    private Long id;

    /**
     * 操作人用户名
     */
    private String username;

    /**
     * 操作人角色（如：admin-管理员，user-普通用户）
     */
    private String role;

    /**
     * 操作描述（如：新增图书、删除用户等）
     */
    private String operation;

    /**
     * 请求方法（如：GET、POST、PUT、DELETE）
     */
    private String method;

    /**
     * 请求URL地址
     */
    private String requestUrl;

    /**
     * 操作人IP地址
     */
    private String ip;

    /**
     * 操作时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createTime;
}
