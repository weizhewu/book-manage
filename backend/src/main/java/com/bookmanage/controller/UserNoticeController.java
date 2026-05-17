package com.bookmanage.controller;

import com.bookmanage.service.NoticeService;
import com.bookmanage.utils.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 用户端 - 公告控制器
 * <p>
 * 供普通用户查看已发布公告的接口。
 * </p>
 */
@RestController
@RequestMapping("/api/user/notice")
public class UserNoticeController {

    @Autowired
    private NoticeService noticeService;

    /**
     * 获取已发布的公告列表
     *
     * @return 已发布的公告列表（status=1）
     */
    @GetMapping("/list")
    public Result list() {
        return noticeService.publishedList();
    }
}
