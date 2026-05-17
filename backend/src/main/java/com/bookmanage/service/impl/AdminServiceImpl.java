package com.bookmanage.service.impl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.bookmanage.entity.Admin;
import com.bookmanage.exception.BusinessException;
import com.bookmanage.mapper.AdminMapper;
import com.bookmanage.service.AdminService;
import com.bookmanage.utils.JwtUtils;
import com.bookmanage.utils.Md5Utils;
import com.bookmanage.utils.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * 管理员服务实现类
 * <p>
 * 实现AdminService接口，提供管理员登录认证、信息查询、密码修改、信息更新等功能。
 * 继承MyBatis-Plus的ServiceImpl，自动获得基本的CRUD能力。
 * </p>
 *
 * @author bookmanage
 */
@Service
public class AdminServiceImpl extends ServiceImpl<AdminMapper, Admin> implements AdminService {

    /**
     * 注入管理员Mapper，用于数据库操作
     */
    @Autowired
    private AdminMapper adminMapper;

    /**
     * 注入JWT工具类，用于生成和解析token
     */
    @Autowired
    private JwtUtils jwtUtils;

    /**
     * 管理员登录
     * <p>
     * 业务流程：
     * 1. 根据用户名查询管理员（包含密码字段）
     * 2. 判断管理员是否存在
     * 3. 将输入密码进行MD5加密后与数据库中的密码比对
     * 4. 验证通过后生成JWT token
     * 5. 返回token和管理员基本信息
     * </p>
     *
     * @param username 登录用户名
     * @param password 登录密码（明文）
     * @return Result 包含token和管理员信息
     */
    @Override
    public Result login(String username, String password) {
        // 根据用户名查询管理员（包含密码字段，用于验证）
        Admin admin = adminMapper.selectByUsername(username);

        // 判断管理员是否存在
        if (admin == null) {
            throw new BusinessException("用户名或密码错误");
        }

        // 将输入的明文密码进行MD5加密，与数据库存储的密文比对
        if (!Md5Utils.md5(password).equals(admin.getPassword())) {
            throw new BusinessException("用户名或密码错误");
        }

        // 登录成功，生成JWT token，角色为admin
        String token = jwtUtils.generateToken(admin.getId(), admin.getUsername(), "admin");

        // 组装返回数据：token和管理员基本信息
        Map<String, Object> data = new HashMap<>(4);
        data.put("token", token);
        // 清除密码字段，不返回给前端
        admin.setPassword(null);
        data.put("adminInfo", admin);

        return Result.success("登录成功", data);
    }

    /**
     * 获取管理员信息
     * <p>
     * 根据ID查询管理员详细信息，密码字段由实体类注解控制不查询。
     * </p>
     *
     * @param id 管理员ID
     * @return Result 包含管理员信息
     */
    @Override
    public Result getInfo(Long id) {
        // 根据ID查询管理员，MyBatis-Plus会自动排除password字段（@TableField(select = false)）
        Admin admin = adminMapper.selectById(id);

        // 判断管理员是否存在
        if (admin == null) {
            throw new BusinessException("管理员不存在");
        }

        return Result.success(admin);
    }

    /**
     * 修改管理员密码
     * <p>
     * 业务流程：
     * 1. 查询管理员信息（包含密码）
     * 2. 验证旧密码是否正确
     * 3. 将新密码进行MD5加密后更新到数据库
     * </p>
     *
     * @param id          管理员ID
     * @param oldPassword 旧密码（明文）
     * @param newPassword 新密码（明文）
     * @return Result 操作结果
     */
    @Override
    public Result updatePassword(Long id, String oldPassword, String newPassword) {
        // 通过selectByUsername的方式无法直接用，这里用selectById然后密码字段不包含
        // 所以需要通过mapper的自定义方法或者直接构造查询来获取带密码的记录
        // 这里利用adminMapper.selectByUsername需要先获取用户名
        Admin admin = adminMapper.selectById(id);
        if (admin == null) {
            throw new BusinessException("管理员不存在");
        }

        // 通过用户名查询包含密码字段的完整管理员信息
        Admin adminWithPassword = adminMapper.selectByUsername(admin.getUsername());

        // 验证旧密码是否正确
        if (!Md5Utils.md5(oldPassword).equals(adminWithPassword.getPassword())) {
            throw new BusinessException("旧密码错误");
        }

        // 构建更新对象，只更新密码和更新时间
        Admin updateAdmin = new Admin();
        updateAdmin.setId(id);
        // 新密码进行MD5加密
        updateAdmin.setPassword(Md5Utils.md5(newPassword));
        updateAdmin.setUpdateTime(LocalDateTime.now());

        // 执行更新操作
        adminMapper.updateById(updateAdmin);

        return Result.success("密码修改成功");
    }

    /**
     * 更新管理员信息
     * <p>
     * 更新管理员的昵称、头像、联系电话、邮箱等基本信息，
     * 自动设置更新时间为当前时间。
     * </p>
     *
     * @param admin 管理员实体（包含需要更新的字段）
     * @return Result 操作结果
     */
    @Override
    public Result updateInfo(Admin admin) {
        // 设置更新时间
        admin.setUpdateTime(LocalDateTime.now());
        // 确保密码字段不被意外更新
        admin.setPassword(null);

        // 使用MyBatis-Plus的updateById方法，只更新非null字段
        adminMapper.updateById(admin);

        return Result.success("信息更新成功");
    }
}
