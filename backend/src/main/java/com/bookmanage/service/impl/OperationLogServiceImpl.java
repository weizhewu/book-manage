package com.bookmanage.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.bookmanage.entity.OperationLog;
import com.bookmanage.mapper.OperationLogMapper;
import com.bookmanage.service.OperationLogService;
import com.bookmanage.utils.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

/**
 * 操作日志服务实现类
 * <p>
 * 实现OperationLogService接口，提供操作日志的分页查询和新增日志记录功能。
 * 日志记录通常由AOP切面或拦截器自动调用，用于系统审计和问题排查。
 * 继承MyBatis-Plus的ServiceImpl，自动获得基本的CRUD能力。
 * </p>
 *
 * @author bookmanage
 */
@Service
public class OperationLogServiceImpl extends ServiceImpl<OperationLogMapper, OperationLog> implements OperationLogService {

    /**
     * 注入操作日志Mapper
     */
    @Autowired
    private OperationLogMapper operationLogMapper;

    /**
     * 分页查询操作日志
     * <p>
     * 按创建时间倒序分页查询所有操作日志记录，
     * 最新的操作日志排在最前面，便于管理员查看。
     * </p>
     *
     * @param pageNum  当前页码
     * @param pageSize 每页数量
     * @return Result 包含分页数据
     */
    @Override
    public Result page(Integer pageNum, Integer pageSize) {
        // 创建分页对象
        Page<OperationLog> page = new Page<>(pageNum, pageSize);

        // 构建查询条件：按创建时间倒序
        LambdaQueryWrapper<OperationLog> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.orderByDesc(OperationLog::getCreateTime);

        // 执行分页查询
        Page<OperationLog> logPage = operationLogMapper.selectPage(page, queryWrapper);

        return Result.success(logPage);
    }

    /**
     * 新增操作日志记录
     * <p>
     * 将用户或管理员的操作行为记录到数据库中，
     * 包括操作人信息、操作内容、请求信息和IP地址等。
     * 创建时间自动设置为当前时间。
     * </p>
     *
     * @param username   操作人用户名
     * @param role       操作人角色（admin-管理员，user-普通用户）
     * @param operation  操作描述（如：新增图书、删除用户等）
     * @param method     请求方法（如：GET、POST、PUT、DELETE）
     * @param requestUrl 请求URL地址
     * @param ip         操作人IP地址
     */
    @Override
    public void addLog(String username, String role, String operation, String method, String requestUrl, String ip) {
        // 构建日志实体
        OperationLog log = OperationLog.builder()
                .username(username)
                .role(role)
                .operation(operation)
                .method(method)
                .requestUrl(requestUrl)
                .ip(ip)
                .createTime(LocalDateTime.now())
                .build();

        // 保存到数据库
        operationLogMapper.insert(log);
    }
}
