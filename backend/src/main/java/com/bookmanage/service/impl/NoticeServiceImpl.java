package com.bookmanage.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.bookmanage.entity.Notice;
import com.bookmanage.mapper.NoticeMapper;
import com.bookmanage.service.NoticeService;
import com.bookmanage.utils.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 公告服务实现类
 * <p>
 * 实现NoticeService接口，提供系统公告的分页查询、发布、编辑、删除
 * 以及用户端已发布公告列表查询等功能。
 * 继承MyBatis-Plus的ServiceImpl，自动获得基本的CRUD能力。
 * </p>
 *
 * @author bookmanage
 */
@Service
public class NoticeServiceImpl extends ServiceImpl<NoticeMapper, Notice> implements NoticeService {

    /**
     * 注入公告Mapper
     */
    @Autowired
    private NoticeMapper noticeMapper;

    /**
     * 分页查询公告（管理员用）
     * <p>
     * 查询所有公告（包括草稿和已发布），按创建时间倒序排列。
     * 管理员可以看到所有状态的公告。
     * </p>
     *
     * @param pageNum  当前页码
     * @param pageSize 每页数量
     * @return Result 包含分页数据
     */
    @Override
    public Result page(Integer pageNum, Integer pageSize) {
        // 创建分页对象
        Page<Notice> page = new Page<>(pageNum, pageSize);

        // 构建查询条件：按创建时间倒序
        LambdaQueryWrapper<Notice> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.orderByDesc(Notice::getCreateTime);

        // 执行分页查询
        Page<Notice> noticePage = noticeMapper.selectPage(page, queryWrapper);

        return Result.success(noticePage);
    }

    /**
     * 获取已发布公告列表（用户端用）
     * <p>
     * 只查询状态为已发布（status=1）的公告，按创建时间倒序排列。
     * 用户端首页或公告页面展示。
     * </p>
     *
     * @return Result 包含已发布公告列表
     */
    @Override
    public Result publishedList() {
        // 构建查询条件：只查已发布的公告
        LambdaQueryWrapper<Notice> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(Notice::getStatus, 1)  // 1-已发布
                .orderByDesc(Notice::getCreateTime);

        // 查询列表
        List<Notice> notices = noticeMapper.selectList(queryWrapper);

        return Result.success(notices);
    }

    /**
     * 发布公告
     * <p>
     * 新增一条公告记录，设置创建时间和更新时间。
     * </p>
     *
     * @param notice 公告实体
     * @return Result 操作结果
     */
    @Override
    public Result add(Notice notice) {
        // 设置创建时间和更新时间
        notice.setCreateTime(LocalDateTime.now());
        notice.setUpdateTime(LocalDateTime.now());

        // 保存到数据库
        noticeMapper.insert(notice);

        return Result.success("公告发布成功");
    }

    /**
     * 编辑公告
     * <p>
     * 修改公告的标题、内容、状态等信息，自动设置更新时间。
     * </p>
     *
     * @param notice 公告实体（包含需要更新的字段）
     * @return Result 操作结果
     */
    @Override
    public Result update(Notice notice) {
        // 设置更新时间
        notice.setUpdateTime(LocalDateTime.now());

        // 使用updateById，只更新非null字段
        noticeMapper.updateById(notice);

        return Result.success("公告更新成功");
    }

    /**
     * 删除公告
     *
     * @param id 公告ID
     * @return Result 操作结果
     */
    @Override
    public Result delete(Long id) {
        // 执行删除
        noticeMapper.deleteById(id);

        return Result.success("公告删除成功");
    }
}
