package com.bookmanage.controller;

import com.bookmanage.entity.Notice;
import com.bookmanage.service.NoticeService;
import com.bookmanage.utils.Result;
import com.bookmanage.utils.ThreadLocalUtils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 管理员 - 公告管理控制器
 * <p>
 * 供管理员使用的公告管理接口，包括公告的发布、编辑、删除和查询。
 * </p>
 */
@RestController
@RequestMapping("/api/admin/notice")
public class NoticeController {

    @Autowired
    private NoticeService noticeService;

    /**
     * 分页查询公告列表（管理员查看全部公告）
     *
     * @param pageNum  页码，默认1
     * @param pageSize 每页数量，默认10
     * @return 分页公告列表数据
     */
    @GetMapping("/page")
    public Result page(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize) {
        return noticeService.page(pageNum, pageSize);
    }

    /**
     * 发布新公告
     *
     * @param notice 公告信息（title、content、status）
     * @return 操作结果
     */
    @PostMapping
    public Result add(@RequestBody Notice notice) {
        // 设置发布者为当前登录的管理员
        notice.setAdminId(ThreadLocalUtils.getCurrentId());
        return noticeService.add(notice);
    }

    /**
     * 编辑公告
     *
     * @param notice 公告信息（必须包含id）
     * @return 操作结果
     */
    @PutMapping
    public Result update(@RequestBody Notice notice) {
        return noticeService.update(notice);
    }

    /**
     * 删除公告
     *
     * @param id 公告ID
     * @return 操作结果
     */
    @DeleteMapping("/{id}")
    public Result delete(@PathVariable Long id) {
        return noticeService.delete(id);
    }
}
