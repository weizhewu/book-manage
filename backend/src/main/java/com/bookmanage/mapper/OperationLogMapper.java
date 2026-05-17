package com.bookmanage.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.bookmanage.entity.OperationLog;
import org.apache.ibatis.annotations.Mapper;

/**
 * 操作日志Mapper接口
 * 继承MyBatis-Plus的BaseMapper，提供基本的CRUD操作
 * 无需自定义SQL，所有操作均通过BaseMapper完成
 *
 * @author bookmanage
 */
@Mapper
public interface OperationLogMapper extends BaseMapper<OperationLog> {
}
