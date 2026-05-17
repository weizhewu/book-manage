package com.bookmanage.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.bookmanage.entity.User;
import com.bookmanage.utils.Result;

/**
 * 用户服务接口
 * <p>
 * 继承MyBatis-Plus的IService接口，提供用户相关的业务操作，
 * 包括用户注册、登录、信息管理以及管理员对用户的管理操作。
 * </p>
 *
 * @author bookmanage
 */
public interface UserService extends IService<User> {

    /**
     * 用户注册
     * <p>
     * 检查用户名是否已存在，若不重复则将密码进行MD5加密后保存用户信息。
     * </p>
     *
     * @param user 用户实体（包含用户名、密码等注册信息）
     * @return Result 操作结果
     */
    Result register(User user);

    /**
     * 用户登录
     * <p>
     * 根据用户名查询用户，验证密码（MD5加密比对），
     * 检查账号状态是否正常，登录成功后生成JWT token返回。
     * </p>
     *
     * @param username 登录用户名
     * @param password 登录密码（明文）
     * @return Result 包含token和用户基本信息
     */
    Result login(String username, String password);

    /**
     * 获取用户信息
     * <p>
     * 根据用户ID查询用户的详细信息（不包含密码）。
     * </p>
     *
     * @param id 用户ID
     * @return Result 包含用户信息
     */
    Result getInfo(Long id);

    /**
     * 修改用户密码
     * <p>
     * 先验证旧密码是否正确，正确则将新密码进行MD5加密后更新。
     * </p>
     *
     * @param id          用户ID
     * @param oldPassword 旧密码（明文）
     * @param newPassword 新密码（明文）
     * @return Result 操作结果
     */
    Result updatePassword(Long id, String oldPassword, String newPassword);

    /**
     * 更新用户信息
     * <p>
     * 更新用户的真实姓名、性别、联系电话、邮箱、头像等基本信息。
     * </p>
     *
     * @param user 用户实体（包含需要更新的字段）
     * @return Result 操作结果
     */
    Result updateInfo(User user);

    /**
     * 分页查询用户列表（管理员用）
     * <p>
     * 支持按用户名和真实姓名进行模糊搜索的分页查询。
     * </p>
     *
     * @param pageNum  当前页码
     * @param pageSize 每页数量
     * @param username 用户名（模糊查询，可为null）
     * @param realName 真实姓名（模糊查询，可为null）
     * @return Result 包含分页数据
     */
    Result page(Integer pageNum, Integer pageSize, String username, String realName);

    /**
     * 新增用户（管理员用）
     * <p>
     * 管理员手动添加用户，检查用户名是否重复，密码进行MD5加密。
     * </p>
     *
     * @param user 用户实体
     * @return Result 操作结果
     */
    Result addUser(User user);

    /**
     * 删除用户（管理员用）
     * <p>
     * 删除前检查该用户是否有未归还的图书，如有则不允许删除。
     * </p>
     *
     * @param id 用户ID
     * @return Result 操作结果
     */
    Result deleteUser(Long id);

    /**
     * 启用/禁用用户
     * <p>
     * 修改用户的账号状态，1-正常，0-禁用。
     * 被禁用的用户将无法登录系统。
     * </p>
     *
     * @param id     用户ID
     * @param status 账号状态（1-正常，0-禁用）
     * @return Result 操作结果
     */
    Result updateStatus(Long id, Integer status);
}
