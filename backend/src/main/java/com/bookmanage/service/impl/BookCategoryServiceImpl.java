package com.bookmanage.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.bookmanage.entity.Book;
import com.bookmanage.entity.BookCategory;
import com.bookmanage.exception.BusinessException;
import com.bookmanage.mapper.BookCategoryMapper;
import com.bookmanage.mapper.BookMapper;
import com.bookmanage.service.BookCategoryService;
import com.bookmanage.utils.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 图书分类服务实现类
 * <p>
 * 实现BookCategoryService接口，提供图书分类的查询、新增、编辑、删除等功能。
 * 继承MyBatis-Plus的ServiceImpl，自动获得基本的CRUD能力。
 * </p>
 *
 * @author bookmanage
 */
@Service
public class BookCategoryServiceImpl extends ServiceImpl<BookCategoryMapper, BookCategory> implements BookCategoryService {

    /**
     * 注入图书分类Mapper
     */
    @Autowired
    private BookCategoryMapper bookCategoryMapper;

    /**
     * 注入图书Mapper，用于删除分类时检查是否有关联图书
     */
    @Autowired
    private BookMapper bookMapper;

    /**
     * 查询所有分类（带图书数量统计）
     * <p>
     * 调用mapper的自定义方法，通过LEFT JOIN统计每个分类下的图书数量。
     * </p>
     *
     * @return Result 包含带图书数量的分类列表
     */
    @Override
    public Result listAll() {
        // 调用自定义SQL查询所有分类及其图书数量
        List<BookCategory> categories = bookCategoryMapper.selectAllWithBookCount();
        return Result.success(categories);
    }

    /**
     * 新增分类
     * <p>
     * 新增前检查分类名称是否已存在，避免重复分类。
     * </p>
     *
     * @param category 分类实体
     * @return Result 操作结果
     */
    @Override
    public Result add(BookCategory category) {
        // 检查分类名称是否已存在
        LambdaQueryWrapper<BookCategory> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(BookCategory::getName, category.getName());
        Long count = bookCategoryMapper.selectCount(queryWrapper);

        if (count > 0) {
            throw new BusinessException("分类名称已存在");
        }

        // 设置创建时间和更新时间
        category.setCreateTime(LocalDateTime.now());
        category.setUpdateTime(LocalDateTime.now());

        // 保存到数据库
        bookCategoryMapper.insert(category);

        return Result.success("分类添加成功");
    }

    /**
     * 编辑分类
     * <p>
     * 修改分类名称和描述，修改前检查新名称是否与其他分类重复。
     * 排除当前分类自身进行名称重复检查。
     * </p>
     *
     * @param category 分类实体（包含需要更新的字段）
     * @return Result 操作结果
     */
    @Override
    public Result update(BookCategory category) {
        // 检查分类名称是否与其他分类重复（排除自身）
        LambdaQueryWrapper<BookCategory> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(BookCategory::getName, category.getName())
                .ne(BookCategory::getId, category.getId());
        Long count = bookCategoryMapper.selectCount(queryWrapper);

        if (count > 0) {
            throw new BusinessException("分类名称已存在");
        }

        // 设置更新时间
        category.setUpdateTime(LocalDateTime.now());

        // 执行更新
        bookCategoryMapper.updateById(category);

        return Result.success("分类更新成功");
    }

    /**
     * 删除分类
     * <p>
     * 删除前检查该分类下是否有图书，如有则不允许删除，
     * 需要先将该分类下的图书移到其他分类或删除后再删除分类。
     * </p>
     *
     * @param id 分类ID
     * @return Result 操作结果
     */
    @Override
    public Result delete(Long id) {
        // 检查该分类下是否有图书
        LambdaQueryWrapper<Book> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Book::getCategoryId, id);
        Long bookCount = bookMapper.selectCount(queryWrapper);

        if (bookCount > 0) {
            throw new BusinessException("该分类下有" + bookCount + "本图书，无法删除");
        }

        // 执行删除
        bookCategoryMapper.deleteById(id);

        return Result.success("分类删除成功");
    }
}
