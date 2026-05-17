package com.bookmanage.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.bookmanage.entity.Book;
import com.bookmanage.entity.BookCategory;
import com.bookmanage.entity.BorrowRecord;
import com.bookmanage.exception.BusinessException;
import com.bookmanage.mapper.BookCategoryMapper;
import com.bookmanage.mapper.BookMapper;
import com.bookmanage.mapper.BorrowRecordMapper;
import com.bookmanage.service.BookService;
import com.bookmanage.utils.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 图书服务实现类
 * <p>
 * 实现BookService接口，提供图书的分页查询、详情查看、新增、编辑、删除
 * 以及首页最新图书和推荐图书列表等功能。
 * 继承MyBatis-Plus的ServiceImpl，自动获得基本的CRUD能力。
 * </p>
 *
 * @author bookmanage
 */
@Service
public class BookServiceImpl extends ServiceImpl<BookMapper, Book> implements BookService {

    /**
     * 注入图书Mapper
     */
    @Autowired
    private BookMapper bookMapper;

    /**
     * 注入图书分类Mapper，用于查询分类名称
     */
    @Autowired
    private BookCategoryMapper bookCategoryMapper;

    /**
     * 注入借阅记录Mapper，用于删除图书时检查在借记录
     */
    @Autowired
    private BorrowRecordMapper borrowRecordMapper;

    /**
     * 分页查询图书列表
     * <p>
     * 调用BookMapper的自定义分页SQL，关联查询分类名称，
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
    @Override
    public Result page(Integer pageNum, Integer pageSize, String name, String author, Long categoryId, Integer status) {
        // 创建分页对象
        Page<Book> page = new Page<>(pageNum, pageSize);

        // 调用自定义的分页查询方法，关联分类表获取分类名称
        IPage<Book> bookPage = bookMapper.selectPageWithCategory(page, name, author, categoryId, status);

        return Result.success(bookPage);
    }

    /**
     * 查询图书详情
     * <p>
     * 根据图书ID查询详细信息，并关联查询所属分类的名称。
     * </p>
     *
     * @param id 图书ID
     * @return Result 包含图书详情（含分类名称）
     */
    @Override
    public Result getById(Long id) {
        // 查询图书基本信息
        Book book = bookMapper.selectById(id);
        if (book == null) {
            throw new BusinessException("图书不存在");
        }

        // 查询所属分类名称
        if (book.getCategoryId() != null) {
            BookCategory category = bookCategoryMapper.selectById(book.getCategoryId());
            if (category != null) {
                book.setCategoryName(category.getName());
            }
        }

        return Result.success(book);
    }

    /**
     * 新增图书
     * <p>
     * 添加新图书到系统中，设置初始可借数量等于总数量，
     * 默认状态为正常（1），设置创建时间和更新时间。
     * </p>
     *
     * @param book 图书实体
     * @return Result 操作结果
     */
    @Override
    public Result add(Book book) {
        // 设置初始可借数量等于总数量
        if (book.getAvailableCount() == null) {
            book.setAvailableCount(book.getTotalCount());
        }
        // 设置默认状态为正常
        if (book.getStatus() == null) {
            book.setStatus(1);
        }
        // 设置创建时间和更新时间
        book.setCreateTime(LocalDateTime.now());
        book.setUpdateTime(LocalDateTime.now());

        // 保存到数据库
        bookMapper.insert(book);

        return Result.success("图书添加成功");
    }

    /**
     * 编辑图书
     * <p>
     * 修改图书的基本信息，自动设置更新时间。
     * </p>
     *
     * @param book 图书实体（包含需要更新的字段）
     * @return Result 操作结果
     */
    @Override
    public Result update(Book book) {
        // 设置更新时间
        book.setUpdateTime(LocalDateTime.now());

        // 使用updateById，只更新非null字段
        bookMapper.updateById(book);

        return Result.success("图书更新成功");
    }

    /**
     * 删除图书
     * <p>
     * 删除前检查该图书是否有在借记录（状态为0-待审核或1-借阅中），
     * 如有在借记录则不允许删除。
     * </p>
     *
     * @param id 图书ID
     * @return Result 操作结果
     */
    @Override
    public Result delete(Long id) {
        // 检查图书是否存在
        Book book = bookMapper.selectById(id);
        if (book == null) {
            throw new BusinessException("图书不存在");
        }

        // 检查是否有在借记录（状态为0待审核或1借阅中）
        LambdaQueryWrapper<BorrowRecord> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(BorrowRecord::getBookId, id)
                .in(BorrowRecord::getStatus, 0, 1);
        Long borrowCount = borrowRecordMapper.selectCount(queryWrapper);

        if (borrowCount > 0) {
            throw new BusinessException("该图书有在借记录，无法删除");
        }

        // 执行删除
        bookMapper.deleteById(id);

        return Result.success("图书删除成功");
    }

    /**
     * 最新图书列表
     * <p>
     * 查询状态正常的图书，按创建时间倒序排列，取前N条记录。
     * 用于前端首页的最新图书展示。
     * </p>
     *
     * @param limit 查询数量
     * @return Result 包含最新图书列表
     */
    @Override
    public Result listNewBooks(int limit) {
        // 构建查询条件：状态正常，按创建时间倒序，限制数量
        LambdaQueryWrapper<Book> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Book::getStatus, 1)
                .orderByDesc(Book::getCreateTime)
                .last("LIMIT " + limit);

        List<Book> books = bookMapper.selectList(queryWrapper);

        return Result.success(books);
    }

    /**
     * 推荐图书列表
     * <p>
     * 查询可借阅的图书（状态正常且可借数量大于0），
     * 按随机顺序排列，取前N条记录，用于前端首页推荐展示。
     * </p>
     *
     * @param limit 查询数量
     * @return Result 包含推荐图书列表
     */
    @Override
    public Result listRecommendBooks(int limit) {
        // 构建查询条件：状态正常、有可借数量，随机排序
        LambdaQueryWrapper<Book> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Book::getStatus, 1)
                .gt(Book::getAvailableCount, 0)
                // 使用MySQL的RAND()函数实现随机排序
                .last("ORDER BY RAND() LIMIT " + limit);

        List<Book> books = bookMapper.selectList(queryWrapper);

        return Result.success(books);
    }
}
