package com.bookmanage.controller;

import com.bookmanage.entity.Book;
import com.bookmanage.service.BookService;
import com.bookmanage.utils.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 管理员 - 图书管理控制器
 * <p>
 * 供管理员使用的图书管理接口，包括图书的增删改查、
 * 支持按书名、作者、分类、状态等多条件筛选查询。
 * </p>
 */
@RestController
@RequestMapping("/api/admin/book")
public class AdminBookController {

    @Autowired
    private BookService bookService;

    /**
     * 分页查询图书列表
     *
     * @param pageNum    页码，默认1
     * @param pageSize   每页数量，默认10
     * @param name       书名（模糊搜索，可选）
     * @param author     作者（模糊搜索，可选）
     * @param categoryId 分类ID（可选）
     * @param status     图书状态（可选）：0-已下架，1-可借阅
     * @return 分页图书列表数据（包含分类名称）
     */
    @GetMapping("/page")
    public Result page(
            @RequestParam(defaultValue = "1") Integer pageNum,
            @RequestParam(defaultValue = "10") Integer pageSize,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String author,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) Integer status) {
        return bookService.page(pageNum, pageSize, name, author, categoryId, status);
    }

    /**
     * 获取图书详情
     *
     * @param id 图书ID
     * @return 图书详细信息（包含分类名称）
     */
    @GetMapping("/{id}")
    public Result getById(@PathVariable Long id) {
        return bookService.getById(id);
    }

    /**
     * 新增图书
     *
     * @param book 图书信息
     * @return 操作结果
     */
    @PostMapping
    public Result add(@RequestBody Book book) {
        return bookService.add(book);
    }

    /**
     * 编辑图书信息
     *
     * @param book 图书信息（必须包含id）
     * @return 操作结果
     */
    @PutMapping
    public Result update(@RequestBody Book book) {
        return bookService.update(book);
    }

    /**
     * 删除图书
     *
     * @param id 图书ID
     * @return 操作结果（如果有在借记录则不允许删除）
     */
    @DeleteMapping("/{id}")
    public Result delete(@PathVariable Long id) {
        return bookService.delete(id);
    }
}
