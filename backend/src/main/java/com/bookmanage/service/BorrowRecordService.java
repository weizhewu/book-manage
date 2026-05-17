package com.bookmanage.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.bookmanage.entity.BorrowRecord;
import com.bookmanage.utils.Result;

/**
 * 借阅记录服务接口
 * <p>
 * 继承MyBatis-Plus的IService接口，提供图书借阅相关的业务操作，
 * 包括申请借阅、审核、归还、逾期标记、借阅记录查询等功能。
 * </p>
 *
 * <p>
 * 借阅状态说明：
 * <ul>
 *     <li>0 - 待审核：用户提交借阅申请，等待管理员审核</li>
 *     <li>1 - 借阅中：管理员审核通过，用户正在借阅</li>
 *     <li>2 - 已归还：用户已归还图书</li>
 *     <li>3 - 已拒绝：管理员拒绝了借阅申请</li>
 *     <li>4 - 已逾期：借阅超过归还截止时间未归还</li>
 * </ul>
 * </p>
 *
 * @author bookmanage
 */
public interface BorrowRecordService extends IService<BorrowRecord> {

    /**
     * 申请借阅
     * <p>
     * 用户申请借阅图书，需进行以下检查：
     * 1. 检查用户状态是否正常（未被禁用）
     * 2. 检查图书是否可借（状态正常且可借数量大于0）
     * 3. 检查用户是否已有该图书的未还记录（避免重复借阅）
     * 创建借阅记录，状态设为0（待审核）。
     * </p>
     *
     * @param userId 用户ID
     * @param bookId 图书ID
     * @return Result 操作结果
     */
    Result applyBorrow(Long userId, Long bookId);

    /**
     * 审核通过借阅申请
     * <p>
     * 管理员审核通过后：
     * 1. 将借阅状态改为1（借阅中）
     * 2. 设置借阅时间为当前时间
     * 3. 设置归还截止时间为30天后
     * 4. 减少图书的可借数量
     * </p>
     *
     * @param id 借阅记录ID
     * @return Result 操作结果
     */
    Result approveBorrow(Long id);

    /**
     * 拒绝借阅申请
     * <p>
     * 管理员拒绝借阅申请，将状态改为3（已拒绝），并记录拒绝原因。
     * </p>
     *
     * @param id     借阅记录ID
     * @param remark 拒绝原因
     * @return Result 操作结果
     */
    Result rejectBorrow(Long id, String remark);

    /**
     * 确认归还图书
     * <p>
     * 管理员确认用户归还图书：
     * 1. 将借阅状态改为2（已归还）
     * 2. 设置实际归还时间为当前时间
     * 3. 增加图书的可借数量
     * </p>
     *
     * @param id 借阅记录ID
     * @return Result 操作结果
     */
    Result returnBook(Long id);

    /**
     * 用户申请归还
     * <p>
     * 用户发起归还申请，简化处理可直接确认归还。
     * </p>
     *
     * @param id 借阅记录ID
     * @return Result 操作结果
     */
    Result applyReturn(Long id);

    /**
     * 标记逾期记录
     * <p>
     * 定时任务调用，查找状态为1（借阅中）且已超过归还截止时间的记录，
     * 批量将状态改为4（已逾期）。
     * </p>
     *
     * @return Result 操作结果，包含标记的逾期记录数量
     */
    Result markOverdue();

    /**
     * 分页查询借阅记录（管理员用）
     * <p>
     * 支持按用户ID、图书名称、借阅状态进行条件筛选的分页查询，
     * 关联查询用户名和图书名称。
     * </p>
     *
     * @param pageNum  当前页码
     * @param pageSize 每页数量
     * @param userId   用户ID（精确查询，可为null）
     * @param bookName 图书名称（模糊查询，可为null）
     * @param status   借阅状态（精确查询，可为null）
     * @return Result 包含分页数据
     */
    Result page(Integer pageNum, Integer pageSize, Long userId, String bookName, Integer status);

    /**
     * 查询我的借阅记录
     * <p>
     * 查询指定用户的借阅记录，支持分页，按创建时间倒序排列。
     * </p>
     *
     * @param userId   用户ID
     * @param pageNum  当前页码
     * @param pageSize 每页数量
     * @return Result 包含分页数据
     */
    Result myBorrows(Long userId, Integer pageNum, Integer pageSize);

    /**
     * 最近借阅记录
     * <p>
     * 查询最近的借阅记录，用于首页展示。
     * </p>
     *
     * @param limit 查询条数
     * @return Result 包含最近借阅记录列表
     */
    Result recentRecords(int limit);

    /**
     * 删除借阅记录
     * <p>
     * 删除异常或已完结的借阅记录。
     * </p>
     *
     * @param id 借阅记录ID
     * @return Result 操作结果
     */
    Result deleteRecord(Long id);
}
