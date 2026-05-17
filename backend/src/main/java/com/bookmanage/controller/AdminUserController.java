package com.bookmanage.controller;

import com.bookmanage.entity.User;
import com.bookmanage.service.UserService;
import com.bookmanage.utils.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 管理员 - 用户管理控制器
 * <p>
 * 供管理员使用的用户管理接口，包括用户的增删改查和状态管理。
 * 所有接口需要管理员身份的JWT token。
 * </p>
 */
@RestController
@RequestMapping("/api/admin/user")
public class AdminUserController {

    @Autowired
    private UserService userService;

    /**
     * 分页查询用户列表
     *
     * @param pageNum  页码，默认1
     * @param pageSize 每页数量，默认10
     * @param username 用户名（模糊搜索，可选）
     * @param realName 真实姓名（模糊搜索，可选）
     * @return 分页用户列表数据
     */
    @GetMapping("/page")
    public Result page(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String username,
            @RequestParam(required = false) String realName) {
        return userService.page(pageNum, pageSize, username, realName);
    }

    /**
     * 新增用户
     *
     * @param user 用户信息
     * @return 操作结果
     */
    @PostMapping
    public Result add(@RequestBody User user) {
        return userService.addUser(user);
    }

    /**
     * 编辑用户信息
     *
     * @param user 用户信息（必须包含id）
     * @return 操作结果
     */
    @PutMapping
    public Result update(@RequestBody User user) {
        return userService.updateInfo(user);
    }

    /**
     * 删除用户
     *
     * @param id 用户ID
     * @return 操作结果
     */
    @DeleteMapping("/{id}")
    public Result delete(@PathVariable Long id) {
        return userService.deleteUser(id);
    }

    /**
     * 修改用户状态（启用/禁用）
     *
     * @param id     用户ID
     * @param status 新状态：0-禁用，1-正常
     * @return 操作结果
     */
    @PutMapping("/status/{id}")
    public Result updateStatus(@PathVariable Long id, @RequestParam Integer status) {
        return userService.updateStatus(id, status);
    }
}
