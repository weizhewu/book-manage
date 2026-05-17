package com.bookmanage.controller;

import com.bookmanage.entity.BookCategory;
import com.bookmanage.service.BookCategoryService;
import com.bookmanage.utils.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

/**
 * 图书分类管理控制器
 * <p>
 * 供管理员使用的图书分类管理接口，包括分类的增删改查。
 * 查询列表时会附带每个分类下的图书数量统计。
 * </p>
 */
@RestController
@RequestMapping("/api/admin/category")
public class BookCategoryController {

    @Autowired
    private BookCategoryService bookCategoryService;

    /**
     * 获取所有图书分类列表（带图书数量统计）
     *
     * @return 分类列表，每个分类包含bookCount字段
     */
    @GetMapping("/list")
    public Result list() {
        return bookCategoryService.listAll();
    }

    /**
     * 新增图书分类
     *
     * @param category 分类信息
     * @return 操作结果
     */
    @PostMapping
    public Result add(@RequestBody BookCategory category) {
        return bookCategoryService.add(category);
    }

    /**
     * 编辑图书分类
     *
     * @param category 分类信息（必须包含id）
     * @return 操作结果
     */
    @PutMapping
    public Result update(@RequestBody BookCategory category) {
        return bookCategoryService.update(category);
    }

    /**
     * 删除图书分类
     *
     * @param id 分类ID
     * @return 操作结果（如果分类下有图书则不允许删除）
     */
    @DeleteMapping("/{id}")
    public Result delete(@PathVariable Long id) {
        return bookCategoryService.delete(id);
    }
}
