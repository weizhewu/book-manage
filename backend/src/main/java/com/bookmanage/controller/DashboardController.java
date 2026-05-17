package com.bookmanage.controller;

import com.bookmanage.service.DashboardService;
import com.bookmanage.utils.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 管理员 - 数据看板控制器
 * <p>
 * 提供管理员首页数据统计接口，包括图书总数、用户总数、
 * 借阅数量、逾期数量和最近借阅记录等数据。
 * </p>
 */
@RestController
@RequestMapping("/api/admin/dashboard")
public class DashboardController {

    @Autowired
    private DashboardService dashboardService;

    /**
     * 获取首页统计数据
     *
     * @return 统计数据，包含bookCount、userCount、borrowCount、overdueCount、recentBorrows
     */
    @GetMapping("/statistics")
    public Result statistics() {
        return dashboardService.getStatistics();
    }
}
