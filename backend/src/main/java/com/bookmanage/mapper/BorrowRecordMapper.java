package com.bookmanage.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.bookmanage.entity.BorrowRecord;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 借阅记录Mapper接口
 * 继承MyBatis-Plus的BaseMapper，提供基本的CRUD操作
 * 自定义方法通过XML映射文件实现
 *
 * @author bookmanage
 */
@Mapper
public interface BorrowRecordMapper extends BaseMapper<BorrowRecord> {

    /**
     * 分页查询借阅记录，关联查询用户名和图书名
     * 支持按用户ID、图书名称、借阅状态进行动态条件筛选
     *
     * @param page     分页参数（页码、每页数量）
     * @param userId   用户ID（精确查询，可为null）
     * @param bookName 图书名称（模糊查询，可为null）
     * @param status   借阅状态（精确查询，可为null）
     * @return 分页结果，包含用户名和图书名
     */
    IPage<BorrowRecord> selectPageWithDetail(Page<BorrowRecord> page,
                                              @Param("userId") Long userId,
                                              @Param("bookName") String bookName,
                                              @Param("status") Integer status);

    /**
     * 查询最近N条借阅记录，关联用户名和图书名
     * 按借阅时间倒序排列
     *
     * @param limit 查询条数
     * @return 最近的借阅记录列表
     */
    List<BorrowRecord> selectRecentRecords(@Param("limit") int limit);

    /**
     * 按借阅状态统计记录数量
     *
     * @param status 借阅状态（0-借阅中，1-已归还，2-已逾期）
     * @return 该状态下的记录数量
     */
    Integer countByStatus(@Param("status") Integer status);
}
