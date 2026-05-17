package com.bookmanage.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.bookmanage.entity.Book;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

/**
 * 图书Mapper接口
 * 继承MyBatis-Plus的BaseMapper，提供基本的CRUD操作
 * 自定义方法通过XML映射文件实现
 *
 * @author bookmanage
 */
@Mapper
public interface BookMapper extends BaseMapper<Book> {

    /**
     * 分页查询图书列表，关联查询分类名称
     * 支持按书名、作者、分类ID、状态进行动态条件筛选
     *
     * @param page       分页参数（页码、每页数量）
     * @param name       书名（模糊查询，可为null）
     * @param author     作者（模糊查询，可为null）
     * @param categoryId 分类ID（精确查询，可为null）
     * @param status     图书状态（精确查询，可为null）
     * @return 分页结果，包含分类名称
     */
    IPage<Book> selectPageWithCategory(Page<Book> page,
                                       @Param("name") String name,
                                       @Param("author") String author,
                                       @Param("categoryId") Long categoryId,
                                       @Param("status") Integer status);
}
