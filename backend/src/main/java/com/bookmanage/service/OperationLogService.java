package com.bookmanage.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.bookmanage.entity.OperationLog;
import com.bookmanage.utils.Result;

/**
 * 操作日志服务接口
 * <p>
 * 继承MyBatis-Plus的IService接口，提供操作日志相关的业务操作，
 * 包括日志的分页查询和新增日志记录等功能。
 * 日志记录通常由AOP切面自动调用，用于审计和问题排查。
 * </p>
 *
 * @author bookmanage
 */
public interface OperationLogService extends IService<OperationLog> {

    /**
     * 分页查询操作日志
     * <p>
     * 按创建时间倒序分页查询所有操作日志记录。
     * </p>
     *
     * @param pageNum  当前页码
     * @param pageSize 每页数量
     * @return Result 包含分页数据
     */
    Result page(Integer pageNum, Integer pageSize);

    /**
     * 新增操作日志记录
     * <p>
     * 记录用户或管理员的操作行为，包括操作人信息、操作内容、请求信息等。
     * 该方法通常由AOP切面或拦截器自动调用。
     * </p>
     *
     * @param username   操作人用户名
     * @param role       操作人角色（admin-管理员，user-普通用户）
     * @param operation  操作描述（如：新增图书、删除用户等）
     * @param method     请求方法（如：GET、POST、PUT、DELETE）
     * @param requestUrl 请求URL地址
     * @param ip         操作人IP地址
     */
    void addLog(String username, String role, String operation, String method, String requestUrl, String ip);
}
