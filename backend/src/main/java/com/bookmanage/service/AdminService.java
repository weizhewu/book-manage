package com.bookmanage.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.bookmanage.entity.Admin;
import com.bookmanage.utils.Result;

/**
 * 管理员服务接口
 * <p>
 * 继承MyBatis-Plus的IService接口，提供管理员相关的业务操作，
 * 包括管理员登录、信息查询、密码修改、信息更新等功能。
 * </p>
 *
 * @author bookmanage
 */
public interface AdminService extends IService<Admin> {

    /**
     * 管理员登录
     * <p>
     * 根据用户名查询管理员，验证密码（MD5加密比对），
     * 登录成功后生成JWT token返回给前端。
     * </p>
     *
     * @param username 登录用户名
     * @param password 登录密码（明文）
     * @return Result 包含token和管理员基本信息
     */
    Result login(String username, String password);

    /**
     * 获取管理员信息
     * <p>
     * 根据管理员ID查询管理员的详细信息（不包含密码）。
     * </p>
     *
     * @param id 管理员ID
     * @return Result 包含管理员信息
     */
    Result getInfo(Long id);

    /**
     * 修改管理员密码
     * <p>
     * 先验证旧密码是否正确，正确则将新密码进行MD5加密后更新。
     * </p>
     *
     * @param id          管理员ID
     * @param oldPassword 旧密码（明文）
     * @param newPassword 新密码（明文）
     * @return Result 操作结果
     */
    Result updatePassword(Long id, String oldPassword, String newPassword);

    /**
     * 更新管理员信息
     * <p>
     * 更新管理员的昵称、头像、联系电话、邮箱等基本信息。
     * </p>
     *
     * @param admin 管理员实体（包含需要更新的字段）
     * @return Result 操作结果
     */
    Result updateInfo(Admin admin);
}
