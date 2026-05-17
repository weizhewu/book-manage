package com.bookmanage.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.bookmanage.entity.Notice;
import com.bookmanage.utils.Result;

/**
 * 公告服务接口
 * <p>
 * 继承MyBatis-Plus的IService接口，提供系统公告相关的业务操作，
 * 包括公告的分页查询、发布、编辑、删除以及用户端公告列表查询等功能。
 * </p>
 *
 * @author bookmanage
 */
public interface NoticeService extends IService<Notice> {

    /**
     * 分页查询公告（管理员用）
     * <p>
     * 查询所有公告（包括草稿和已发布），按创建时间倒序排列。
     * </p>
     *
     * @param pageNum  当前页码
     * @param pageSize 每页数量
     * @return Result 包含分页数据
     */
    Result page(Integer pageNum, Integer pageSize);

    /**
     * 获取已发布公告列表（用户端用）
     * <p>
     * 只查询状态为已发布（status=1）的公告，按创建时间倒序排列。
     * </p>
     *
     * @return Result 包含已发布公告列表
     */
    Result publishedList();

    /**
     * 发布公告
     * <p>
     * 新增一条公告记录。
     * </p>
     *
     * @param notice 公告实体
     * @return Result 操作结果
     */
    Result add(Notice notice);

    /**
     * 编辑公告
     * <p>
     * 修改公告的标题、内容、状态等信息。
     * </p>
     *
     * @param notice 公告实体（包含需要更新的字段）
     * @return Result 操作结果
     */
    Result update(Notice notice);

    /**
     * 删除公告
     *
     * @param id 公告ID
     * @return Result 操作结果
     */
    Result delete(Long id);
}
