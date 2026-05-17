package com.bookmanage.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.bookmanage.entity.Book;
import com.bookmanage.utils.Result;

/**
 * 图书服务接口
 * <p>
 * 继承MyBatis-Plus的IService接口，提供图书相关的业务操作，
 * 包括图书的分页查询、详情查看、新增、编辑、删除以及首页展示等功能。
 * </p>
 *
 * @author bookmanage
 */
public interface BookService extends IService<Book> {

    /**
     * 分页查询图书列表
     * <p>
     * 调用mapper自定义的分页SQL，关联查询分类名称，
     * 支持按书名、作者、分类ID、状态进行动态条件筛选。
     * </p>
     *
     * @param pageNum    当前页码
     * @param pageSize   每页数量
     * @param name       书名（模糊查询，可为null）
     * @param author     作者（模糊查询，可为null）
     * @param categoryId 分类ID（精确查询，可为null）
     * @param status     图书状态（精确查询，可为null）
     * @return Result 包含分页数据
     */
    Result page(Integer pageNum, Integer pageSize, String name, String author, Long categoryId, Integer status);

    /**
     * 查询图书详情
     * <p>
     * 根据图书ID查询图书的详细信息，包括所属分类名称。
     * </p>
     *
     * @param id 图书ID
     * @return Result 包含图书详情
     */
    Result getById(Long id);

    /**
     * 新增图书
     * <p>
     * 添加新图书到系统中，设置初始可借数量等于总数量。
     * </p>
     *
     * @param book 图书实体
     * @return Result 操作结果
     */
    Result add(Book book);

    /**
     * 编辑图书
     * <p>
     * 修改图书的基本信息，如书名、作者、出版社、简介等。
     * </p>
     *
     * @param book 图书实体（包含需要更新的字段）
     * @return Result 操作结果
     */
    Result update(Book book);

    /**
     * 删除图书
     * <p>
     * 删除前检查该图书是否有在借记录（状态为借阅中），如有则不允许删除。
     * </p>
     *
     * @param id 图书ID
     * @return Result 操作结果
     */
    Result delete(Long id);

    /**
     * 最新图书列表
     * <p>
     * 按创建时间倒序查询指定数量的图书，用于前端首页展示。
     * </p>
     *
     * @param limit 查询数量
     * @return Result 包含图书列表
     */
    Result listNewBooks(int limit);

    /**
     * 推荐图书列表
     * <p>
     * 查询可借阅的图书，按一定规则排序（如随机），用于前端首页推荐展示。
     * </p>
     *
     * @param limit 查询数量
     * @return Result 包含推荐图书列表
     */
    Result listRecommendBooks(int limit);
}
