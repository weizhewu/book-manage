package com.bookmanage.controller;

import com.bookmanage.service.BorrowRecordService;
import com.bookmanage.utils.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 管理员 - 借阅管理控制器
 * <p>
 * 供管理员使用的借阅记录管理接口，包括借阅审核、归还确认、
 * 逾期标记、记录查询和删除等功能。
 * </p>
 */
@RestController
@RequestMapping("/api/admin/borrow")
public class BorrowController {

    @Autowired
    private BorrowRecordService borrowRecordService;

    /**
     * 分页查询借阅记录
     *
     * @param pageNum  页码，默认1
     * @param pageSize 每页数量，默认10
     * @param userId   用户ID（可选）
     * @param bookName 图书名称（模糊搜索，可选）
     * @param status   借阅状态（可选）：0-待审核，1-借阅中，2-已归还，3-已拒绝，4-已逾期
     * @return 分页借阅记录列表（包含用户名和图书名）
     */
    @GetMapping("/page")
    public Result page(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) Long userId,
            @RequestParam(required = false) String bookName,
            @RequestParam(required = false) Integer status) {
        return borrowRecordService.page(pageNum, pageSize, userId, bookName, status);
    }

    /**
     * 审核通过借阅申请
     * <p>
     * 将借阅记录状态从"待审核"改为"借阅中"，
     * 设置借阅时间和归还截止时间，减少图书可借数量。
     * </p>
     *
     * @param id 借阅记录ID
     * @return 操作结果
     */
    @PutMapping("/approve/{id}")
    public Result approve(@PathVariable Long id) {
        return borrowRecordService.approveBorrow(id);
    }

    /**
     * 拒绝借阅申请
     *
     * @param id     借阅记录ID
     * @param params 包含remark（拒绝原因）的Map
     * @return 操作结果
     */
    @PutMapping("/reject/{id}")
    public Result reject(@PathVariable Long id, @RequestBody(required = false) Map<String, String> params) {
        String remark = params != null ? params.get("remark") : "";
        return borrowRecordService.rejectBorrow(id, remark);
    }

    /**
     * 确认归还图书
     * <p>
     * 将借阅记录状态改为"已归还"，设置归还时间，增加图书可借数量。
     * </p>
     *
     * @param id 借阅记录ID
     * @return 操作结果
     */
    @PutMapping("/return/{id}")
    public Result returnBook(@PathVariable Long id) {
        return borrowRecordService.returnBook(id);
    }

    /**
     * 批量标记逾期记录
     * <p>
     * 检查所有"借阅中"状态且已超过归还截止时间的记录，批量标记为"已逾期"。
     * </p>
     *
     * @return 操作结果，包含标记的逾期记录数量
     */
    @PutMapping("/overdue")
    public Result markOverdue() {
        return borrowRecordService.markOverdue();
    }

    /**
     * 删除异常借阅记录
     *
     * @param id 借阅记录ID
     * @return 操作结果
     */
    @DeleteMapping("/{id}")
    public Result delete(@PathVariable Long id) {
        return borrowRecordService.deleteRecord(id);
    }
}
