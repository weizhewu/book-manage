package com.bookmanage.controller;

import com.bookmanage.entity.User;
import com.bookmanage.service.AdminService;
import com.bookmanage.service.UserService;
import com.bookmanage.utils.Result;
import com.bookmanage.utils.ThreadLocalUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 认证控制器
 * <p>
 * 处理管理员和用户的登录、注册、获取信息、修改密码等认证相关请求。
 * 登录和注册接口不需要JWT认证（已在WebMvcConfig中排除）。
 * </p>
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    @Autowired
    private AdminService adminService;

    @Autowired
    private UserService userService;

    /**
     * 管理员登录
     *
     * @param params 包含username和password的Map
     * @return 登录成功返回token和管理员信息
     */
    @PostMapping("/admin/login")
    public Result adminLogin(@RequestBody Map<String, String> params) {
        String username = params.get("username");
        String password = params.get("password");
        return adminService.login(username, password);
    }

    /**
     * 用户登录
     *
     * @param params 包含username和password的Map
     * @return 登录成功返回token和用户信息
     */
    @PostMapping("/user/login")
    public Result userLogin(@RequestBody Map<String, String> params) {
        String username = params.get("username");
        String password = params.get("password");
        return userService.login(username, password);
    }

    /**
     * 用户注册
     *
     * @param user 用户注册信息
     * @return 注册结果
     */
    @PostMapping("/user/register")
    public Result userRegister(@RequestBody User user) {
        return userService.register(user);
    }

    /**
     * 获取当前登录用户/管理员信息
     * <p>
     * 根据ThreadLocal中存储的角色信息判断是管理员还是普通用户，
     * 然后调用对应的Service获取详细信息。
     * </p>
     *
     * @return 当前登录用户的详细信息
     */
    @GetMapping("/info")
    public Result getInfo() {
        Long id = ThreadLocalUtils.getCurrentId();
        String role = ThreadLocalUtils.getCurrentRole();
        if ("admin".equals(role)) {
            return adminService.getInfo(id);
        } else {
            return userService.getInfo(id);
        }
    }

    /**
     * 修改密码
     * <p>
     * 根据当前登录角色调用对应的修改密码方法。
     * </p>
     *
     * @param params 包含oldPassword和newPassword的Map
     * @return 操作结果
     */
    @PutMapping("/password")
    public Result updatePassword(@RequestBody Map<String, String> params) {
        String oldPassword = params.get("oldPassword");
        String newPassword = params.get("newPassword");
        Long id = ThreadLocalUtils.getCurrentId();
        String role = ThreadLocalUtils.getCurrentRole();
        if ("admin".equals(role)) {
            return adminService.updatePassword(id, oldPassword, newPassword);
        } else {
            return userService.updatePassword(id, oldPassword, newPassword);
        }
    }
}
