package com.bookmanage.controller;

import com.bookmanage.entity.User;
import com.bookmanage.service.UserService;
import com.bookmanage.utils.Result;
import com.bookmanage.utils.ThreadLocalUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 用户端 - 个人信息控制器
 * <p>
 * 供普通用户管理个人信息的接口，包括查看信息、修改信息和修改密码。
 * </p>
 */
@RestController
@RequestMapping("/api/user/info")
public class UserInfoController {

    @Autowired
    private UserService userService;

    /**
     * 获取当前用户的个人信息
     *
     * @return 用户详细信息
     */
    @GetMapping
    public Result getInfo() {
        Long userId = ThreadLocalUtils.getCurrentId();
        return userService.getInfo(userId);
    }

    /**
     * 更新当前用户的个人信息
     *
     * @param user 要更新的用户信息
     * @return 操作结果
     */
    @PutMapping
    public Result updateInfo(@RequestBody User user) {
        // 确保只能修改自己的信息
        user.setId(ThreadLocalUtils.getCurrentId());
        return userService.updateInfo(user);
    }

    /**
     * 修改当前用户的密码
     *
     * @param params 包含oldPassword和newPassword的Map
     * @return 操作结果
     */
    @PutMapping("/password")
    public Result updatePassword(@RequestBody Map<String, String> params) {
        String oldPassword = params.get("oldPassword");
        String newPassword = params.get("newPassword");
        Long userId = ThreadLocalUtils.getCurrentId();
        return userService.updatePassword(userId, oldPassword, newPassword);
    }
}
