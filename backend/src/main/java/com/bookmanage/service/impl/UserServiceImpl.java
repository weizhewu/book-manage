package com.bookmanage.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.bookmanage.entity.BorrowRecord;
import com.bookmanage.entity.User;
import com.bookmanage.exception.BusinessException;
import com.bookmanage.mapper.BorrowRecordMapper;
import com.bookmanage.mapper.UserMapper;
import com.bookmanage.service.UserService;
import com.bookmanage.utils.JwtUtils;
import com.bookmanage.utils.Md5Utils;
import com.bookmanage.utils.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.util.StringUtils;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * 用户服务实现类
 * <p>
 * 实现UserService接口，提供用户注册、登录、信息管理以及管理员对用户的管理操作。
 * 继承MyBatis-Plus的ServiceImpl，自动获得基本的CRUD能力。
 * </p>
 *
 * @author bookmanage
 */
@Service
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {

    /**
     * 注入用户Mapper
     */
    @Autowired
    private UserMapper userMapper;

    /**
     * 注入借阅记录Mapper，用于删除用户时检查未归还图书
     */
    @Autowired
    private BorrowRecordMapper borrowRecordMapper;

    /**
     * 注入JWT工具类
     */
    @Autowired
    private JwtUtils jwtUtils;

    /**
     * 用户注册
     * <p>
     * 业务流程：
     * 1. 检查用户名是否已被注册
     * 2. 将密码进行MD5加密
     * 3. 设置默认状态为正常（1）
     * 4. 设置创建时间和更新时间
     * 5. 保存用户信息到数据库
     * </p>
     *
     * @param user 用户实体（包含用户名、密码等注册信息）
     * @return Result 操作结果
     */
    @Override
    public Result register(User user) {
        // 检查用户名是否已存在
        User existUser = userMapper.selectByUsername(user.getUsername());
        if (existUser != null) {
            throw new BusinessException("用户名已存在");
        }

        // 密码进行MD5加密
        user.setPassword(Md5Utils.md5(user.getPassword()));
        // 设置默认状态为正常
        user.setStatus(1);
        // 设置创建时间和更新时间
        user.setCreateTime(LocalDateTime.now());
        user.setUpdateTime(LocalDateTime.now());

        // 保存到数据库
        userMapper.insert(user);

        return Result.success("注册成功");
    }

    /**
     * 用户登录
     * <p>
     * 业务流程：
     * 1. 根据用户名查询用户（包含密码字段）
     * 2. 判断用户是否存在
     * 3. 验证密码（MD5加密比对）
     * 4. 检查账号状态是否正常
     * 5. 生成JWT token并返回
     * </p>
     *
     * @param username 登录用户名
     * @param password 登录密码（明文）
     * @return Result 包含token和用户信息
     */
    @Override
    public Result login(String username, String password) {
        // 根据用户名查询用户（包含密码字段）
        User user = userMapper.selectByUsername(username);

        // 判断用户是否存在
        if (user == null) {
            throw new BusinessException("用户名或密码错误");
        }

        // 验证密码
        if (!Md5Utils.md5(password).equals(user.getPassword())) {
            throw new BusinessException("用户名或密码错误");
        }

        // 检查账号状态（0-禁用）
        if (user.getStatus() == 0) {
            throw new BusinessException("该账号已被禁用，请联系管理员");
        }

        // 生成JWT token，角色为user
        String token = jwtUtils.generateToken(user.getId(), user.getUsername(), "user");

        // 组装返回数据
        Map<String, Object> data = new HashMap<>(4);
        data.put("token", token);
        // 清除密码字段
        user.setPassword(null);
        data.put("userInfo", user);

        return Result.success("登录成功", data);
    }

    /**
     * 获取用户信息
     *
     * @param id 用户ID
     * @return Result 包含用户信息
     */
    @Override
    public Result getInfo(Long id) {
        // 根据ID查询用户，密码字段自动排除
        User user = userMapper.selectById(id);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        return Result.success(user);
    }

    /**
     * 修改用户密码
     * <p>
     * 业务流程：
     * 1. 查询用户信息
     * 2. 通过用户名查询包含密码的完整记录
     * 3. 验证旧密码
     * 4. 新密码MD5加密后更新
     * </p>
     *
     * @param id          用户ID
     * @param oldPassword 旧密码（明文）
     * @param newPassword 新密码（明文）
     * @return Result 操作结果
     */
    @Override
    public Result updatePassword(Long id, String oldPassword, String newPassword) {
        // 查询用户基本信息
        User user = userMapper.selectById(id);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }

        // 查询包含密码字段的完整用户信息
        User userWithPassword = userMapper.selectByUsername(user.getUsername());

        // 验证旧密码
        if (!Md5Utils.md5(oldPassword).equals(userWithPassword.getPassword())) {
            throw new BusinessException("旧密码错误");
        }

        // 构建更新对象
        User updateUser = new User();
        updateUser.setId(id);
        updateUser.setPassword(Md5Utils.md5(newPassword));
        updateUser.setUpdateTime(LocalDateTime.now());

        // 执行更新
        userMapper.updateById(updateUser);

        return Result.success("密码修改成功");
    }

    /**
     * 更新用户信息
     *
     * @param user 用户实体（包含需要更新的字段）
     * @return Result 操作结果
     */
    @Override
    public Result updateInfo(User user) {
        // 设置更新时间
        user.setUpdateTime(LocalDateTime.now());
        // 确保密码字段不被意外更新
        user.setPassword(null);

        // 使用updateById，只更新非null字段
        userMapper.updateById(user);

        return Result.success("信息更新成功");
    }

    /**
     * 分页查询用户列表（管理员用）
     * <p>
     * 使用MyBatis-Plus的分页插件，支持按用户名和真实姓名进行模糊搜索。
     * 查询结果按创建时间倒序排列。
     * </p>
     *
     * @param pageNum  当前页码
     * @param pageSize 每页数量
     * @param username 用户名（模糊查询，可为null）
     * @param realName 真实姓名（模糊查询，可为null）
     * @return Result 包含分页数据
     */
    @Override
    public Result page(Integer pageNum, Integer pageSize, String username, String realName) {
        // 创建分页对象
        Page<User> page = new Page<>(pageNum, pageSize);

        // 构建查询条件
        LambdaQueryWrapper<User> queryWrapper = new LambdaQueryWrapper<>();
        // 按用户名模糊查询（如果参数不为空）
        queryWrapper.like(StringUtils.hasText(username), User::getUsername, username);
        // 按真实姓名模糊查询（如果参数不为空）
        queryWrapper.like(StringUtils.hasText(realName), User::getRealName, realName);
        // 按创建时间倒序排列
        queryWrapper.orderByDesc(User::getCreateTime);

        // 执行分页查询
        Page<User> userPage = userMapper.selectPage(page, queryWrapper);

        return Result.success(userPage);
    }

    /**
     * 新增用户（管理员用）
     * <p>
     * 管理员手动添加用户，检查用户名是否重复，密码进行MD5加密，
     * 设置默认状态和时间字段。
     * </p>
     *
     * @param user 用户实体
     * @return Result 操作结果
     */
    @Override
    public Result addUser(User user) {
        // 检查用户名是否已存在
        User existUser = userMapper.selectByUsername(user.getUsername());
        if (existUser != null) {
            throw new BusinessException("用户名已存在");
        }

        // 密码MD5加密
        user.setPassword(Md5Utils.md5(user.getPassword()));
        // 设置默认状态为正常
        if (user.getStatus() == null) {
            user.setStatus(1);
        }
        // 设置创建时间和更新时间
        user.setCreateTime(LocalDateTime.now());
        user.setUpdateTime(LocalDateTime.now());

        // 保存到数据库
        userMapper.insert(user);

        return Result.success("用户添加成功");
    }

    /**
     * 删除用户（管理员用）
     * <p>
     * 删除前检查该用户是否有未归还的图书（状态为0-待审核或1-借阅中），
     * 如有未归还图书则不允许删除。
     * </p>
     *
     * @param id 用户ID
     * @return Result 操作结果
     */
    @Override
    public Result deleteUser(Long id) {
        // 检查用户是否存在
        User user = userMapper.selectById(id);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }

        // 检查是否有未归还的借阅记录（状态为0待审核或1借阅中）
        LambdaQueryWrapper<BorrowRecord> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(BorrowRecord::getUserId, id)
                .in(BorrowRecord::getStatus, 0, 1);
        Long borrowCount = borrowRecordMapper.selectCount(queryWrapper);

        if (borrowCount > 0) {
            throw new BusinessException("该用户有未归还的图书，无法删除");
        }

        // 执行删除
        userMapper.deleteById(id);

        return Result.success("用户删除成功");
    }

    /**
     * 启用/禁用用户
     * <p>
     * 修改用户的账号状态。被禁用的用户将无法登录系统。
     * </p>
     *
     * @param id     用户ID
     * @param status 账号状态（1-正常，0-禁用）
     * @return Result 操作结果
     */
    @Override
    public Result updateStatus(Long id, Integer status) {
        // 构建更新对象
        User user = new User();
        user.setId(id);
        user.setStatus(status);
        user.setUpdateTime(LocalDateTime.now());

        // 执行更新
        userMapper.updateById(user);

        // 根据状态返回不同的提示信息
        String message = status == 1 ? "用户已启用" : "用户已禁用";
        return Result.success(message);
    }
}
