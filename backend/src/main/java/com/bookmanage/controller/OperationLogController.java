package com.bookmanage.controller;

import com.bookmanage.service.OperationLogService;
import com.bookmanage.utils.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 管理员 - 操作日志控制器
 * <p>
 * 供管理员查看系统操作日志记录，便于系统管理和问题排查。
 * </p>
 */
@RestController
@RequestMapping("/api/admin/log")
public class OperationLogController {

    @Autowired
    private OperationLogService operationLogService;

    /**
     * 分页查询操作日志
     *
     * @param pageNum  页码，默认1
     * @param pageSize 每页数量，默认10
     * @return 分页日志列表数据
     */
    @GetMapping("/page")
    public Result page(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        return operationLogService.page(pageNum, pageSize);
    }
}
