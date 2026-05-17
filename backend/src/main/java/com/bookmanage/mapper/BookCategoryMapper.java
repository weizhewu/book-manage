package com.bookmanage.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.bookmanage.entity.BookCategory;
import org.apache.ibatis.annotations.Mapper;

import java.util.List;

/**
 * 图书分类Mapper接口
 * 继承MyBatis-Plus的BaseMapper，提供基本的CRUD操作
 * 自定义方法通过XML映射文件实现
 *
 * @author bookmanage
 */
@Mapper
public interface BookCategoryMapper extends BaseMapper<BookCategory> {

    /**
     * 查询所有分类并统计每个分类下的图书数量
     * 通过LEFT JOIN book表并使用COUNT进行统计
     *
     * @return 包含图书数量的分类列表
     */
    List<BookCategory> selectAllWithBookCount();
}
