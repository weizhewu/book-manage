package com.bookmanage.controller;

import com.bookmanage.service.BorrowRecordService;
import com.bookmanage.utils.Result;
import com.bookmanage.utils.ThreadLocalUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 用户端 - 借阅控制器
 * <p>
 * 供普通用户使用的借阅相关接口，包括申请借阅、申请归还
 * 和查看个人借阅记录等功能。
 * </p>
 */
@RestController
@RequestMapping("/api/user/borrow")
public class UserBorrowController {

    @Autowired
    private BorrowRecordService borrowRecordService;

    /**
     * 申请借阅图书
     *
     * @param bookId 要借阅的图书ID
     * @return 操作结果
     */
    @PostMapping("/apply/{bookId}")
    public Result applyBorrow(@PathVariable Long bookId) {
        Long userId = ThreadLocalUtils.getCurrentId();
        return borrowRecordService.applyBorrow(userId, bookId);
    }

    /**
     * 申请归还图书
     *
     * @param id 借阅记录ID
     * @return 操作结果
     */
    @PutMapping("/return/{id}")
    public Result applyReturn(@PathVariable Long id) {
        return borrowRecordService.returnBook(id);
    }

    /**
     * 查看我的借阅记录
     *
     * @param pageNum  页码，默认1
     * @param pageSize 每页数量，默认10
     * @return 当前用户的借阅记录列表
     */
    @GetMapping("/my")
    public Result myBorrows(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        Long userId = ThreadLocalUtils.getCurrentId();
        return borrowRecordService.myBorrows(userId, pageNum, pageSize);
    }
}
