package com.bookmanage.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.bookmanage.entity.Admin;
import org.apache.ibatis.annotations.Mapper;

/**
 * 管理员Mapper接口
 * 继承MyBatis-Plus的BaseMapper，提供基本的CRUD操作
 * 自定义方法通过XML映射文件实现
 *
 * @author bookmanage
 */
@Mapper
public interface AdminMapper extends BaseMapper<Admin> {

    /**
     * 根据用户名查询管理员信息（包含密码字段，用于登录验证）
     *
     * @param username 登录用户名
     * @return 管理员实体，未找到返回null
     */
    Admin selectByUsername(String username);
}
