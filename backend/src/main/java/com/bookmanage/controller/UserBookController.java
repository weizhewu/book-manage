package com.bookmanage.controller;

import com.bookmanage.service.BookCategoryService;
import com.bookmanage.service.BookService;
import com.bookmanage.utils.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 用户端 - 图书浏览控制器
 * <p>
 * 供普通用户使用的图书浏览接口，包括图书列表查询、详情查看、
 * 最新图书、推荐图书和分类列表等功能。
 * 只展示状态为"可借阅"(status=1)的图书。
 * </p>
 */
@RestController
@RequestMapping("/api/user/book")
public class UserBookController {

    @Autowired
    private BookService bookService;

    @Autowired
    private BookCategoryService bookCategoryService;

    /**
     * 分页查询图书列表（仅显示上架图书）
     *
     * @param pageNum    页码，默认1
     * @param pageSize   每页数量，默认10
     * @param name       书名（模糊搜索，可选）
     * @param author     作者（模糊搜索，可选）
     * @param categoryId 分类ID（可选）
     * @return 分页图书列表数据
     */
    @GetMapping("/page")
    public Result page(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String author,
            @RequestParam(required = false) Long categoryId) {
        // 用户端只查看上架图书（status=1）
        return bookService.page(pageNum, pageSize, name, author, categoryId, 1);
    }

    /**
     * 获取图书详情
     *
     * @param id 图书ID
     * @return 图书详细信息
     */
    @GetMapping("/{id}")
    public Result getById(@PathVariable Long id) {
        return bookService.getById(id);
    }

    /**
     * 获取最新图书列表（首页展示用）
     *
     * @return 最新的6本图书
     */
    @GetMapping("/new")
    public Result newBooks() {
        return bookService.listNewBooks(6);
    }

    /**
     * 获取推荐图书列表（首页展示用）
     *
     * @return 推荐的6本图书
     */
    @GetMapping("/recommend")
    public Result recommendBooks() {
        return bookService.listRecommendBooks(6);
    }

    /**
     * 获取图书分类列表（用户端分类筛选用）
     *
     * @return 分类列表
     */
    @GetMapping("/category/list")
    public Result categoryList() {
        return bookCategoryService.listAll();
    }
}
