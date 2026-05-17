package com.bookmanage.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.bookmanage.entity.BookCategory;
import com.bookmanage.utils.Result;

/**
 * 图书分类服务接口
 * <p>
 * 继承MyBatis-Plus的IService接口，提供图书分类相关的业务操作，
 * 包括分类的查询、新增、编辑、删除等功能。
 * </p>
 *
 * @author bookmanage
 */
public interface BookCategoryService extends IService<BookCategory> {

    /**
     * 查询所有分类（带图书数量统计）
     * <p>
     * 查询所有图书分类，并统计每个分类下的图书数量，
     * 用于分类管理页面和下拉选择框的数据展示。
     * </p>
     *
     * @return Result 包含分类列表（每个分类包含bookCount字段）
     */
    Result listAll();

    /**
     * 新增分类
     * <p>
     * 新增图书分类前检查分类名称是否已存在，避免重复。
     * </p>
     *
     * @param category 分类实体
     * @return Result 操作结果
     */
    Result add(BookCategory category);

    /**
     * 编辑分类
     * <p>
     * 修改分类名称和描述，修改前检查新名称是否与其他分类重复。
     * </p>
     *
     * @param category 分类实体（包含需要更新的字段）
     * @return Result 操作结果
     */
    Result update(BookCategory category);

    /**
     * 删除分类
     * <p>
     * 删除前检查该分类下是否有图书，如有则不允许删除。
     * </p>
     *
     * @param id 分类ID
     * @return Result 操作结果
     */
    Result delete(Long id);
}
