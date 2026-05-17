package com.bookmanage.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.bookmanage.entity.Book;
import com.bookmanage.entity.BorrowRecord;
import com.bookmanage.entity.User;
import com.bookmanage.exception.BusinessException;
import com.bookmanage.mapper.BookMapper;
import com.bookmanage.mapper.BorrowRecordMapper;
import com.bookmanage.mapper.UserMapper;
import com.bookmanage.service.BorrowRecordService;
import com.bookmanage.utils.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 借阅记录服务实现类
 * <p>
 * 实现BorrowRecordService接口，提供图书借阅全流程的业务操作，
 * 包括申请借阅、审核、归还、逾期标记、借阅记录查询等。
 * 继承MyBatis-Plus的ServiceImpl，自动获得基本的CRUD能力。
 * </p>
 *
 * <p>
 * 借阅状态流转：
 * 申请借阅(0-待审核) -> 审核通过(1-借阅中) -> 确认归还(2-已归还)
 *                    -> 拒绝(3-已拒绝)
 *                    -> 逾期未还(4-已逾期) -> 确认归还(2-已归还)
 * </p>
 *
 * @author bookmanage
 */
@Service
public class BorrowRecordServiceImpl extends ServiceImpl<BorrowRecordMapper, BorrowRecord> implements BorrowRecordService {

    /**
     * 注入借阅记录Mapper
     */
    @Autowired
    private BorrowRecordMapper borrowRecordMapper;

    /**
     * 注入图书Mapper，用于借还操作时修改图书可借数量
     */
    @Autowired
    private BookMapper bookMapper;

    /**
     * 注入用户Mapper，用于检查用户状态
     */
    @Autowired
    private UserMapper userMapper;

    /**
     * 申请借阅
     * <p>
     * 业务流程：
     * 1. 检查用户状态是否正常（未被禁用）
     * 2. 检查图书是否存在且状态正常
     * 3. 检查图书可借数量是否大于0
     * 4. 检查用户是否已有该图书的未完结借阅记录（状态为0或1）
     * 5. 创建借阅记录，状态设为0（待审核）
     * </p>
     *
     * @param userId 用户ID
     * @param bookId 图书ID
     * @return Result 操作结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result applyBorrow(Long userId, Long bookId) {
        // 1. 检查用户状态
        User user = userMapper.selectById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        if (user.getStatus() == 0) {
            throw new BusinessException("您的账号已被禁用，无法借阅");
        }

        // 2. 检查图书是否存在且状态正常
        Book book = bookMapper.selectById(bookId);
        if (book == null) {
            throw new BusinessException("图书不存在");
        }
        if (book.getStatus() == 0) {
            throw new BusinessException("该图书已下架，无法借阅");
        }

        // 3. 检查图书可借数量
        if (book.getAvailableCount() <= 0) {
            throw new BusinessException("该图书已无可借数量");
        }

        // 4. 检查用户是否已有该图书的未完结借阅记录
        LambdaQueryWrapper<BorrowRecord> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(BorrowRecord::getUserId, userId)
                .eq(BorrowRecord::getBookId, bookId)
                .in(BorrowRecord::getStatus, 0, 1, 4);
        Long existCount = borrowRecordMapper.selectCount(queryWrapper);

        if (existCount > 0) {
            throw new BusinessException("您已有该图书的借阅记录，请勿重复申请");
        }

        // 5. 创建借阅记录
        BorrowRecord record = BorrowRecord.builder()
                .userId(userId)
                .bookId(bookId)
                .status(0)  // 0-待审核
                .createTime(LocalDateTime.now())
                .updateTime(LocalDateTime.now())
                .build();

        borrowRecordMapper.insert(record);

        return Result.success("借阅申请已提交，等待管理员审核");
    }

    /**
     * 审核通过借阅申请
     * <p>
     * 业务流程：
     * 1. 查询借阅记录并验证状态（必须为0-待审核）
     * 2. 查询图书并检查可借数量
     * 3. 更新借阅记录：状态改为1（借阅中），设置借阅时间和归还截止时间
     * 4. 减少图书的可借数量
     * 使用@Transactional保证数据一致性。
     * </p>
     *
     * @param id 借阅记录ID
     * @return Result 操作结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result approveBorrow(Long id) {
        // 1. 查询借阅记录
        BorrowRecord record = borrowRecordMapper.selectById(id);
        if (record == null) {
            throw new BusinessException("借阅记录不存在");
        }
        // 检查状态是否为待审核
        if (record.getStatus() != 0) {
            throw new BusinessException("该记录不是待审核状态，无法审核");
        }

        // 2. 查询图书并检查可借数量
        Book book = bookMapper.selectById(record.getBookId());
        if (book == null) {
            throw new BusinessException("关联图书不存在");
        }
        if (book.getAvailableCount() <= 0) {
            throw new BusinessException("该图书已无可借数量，无法通过审核");
        }

        // 3. 更新借阅记录
        LocalDateTime now = LocalDateTime.now();
        BorrowRecord updateRecord = new BorrowRecord();
        updateRecord.setId(id);
        updateRecord.setStatus(1);  // 1-借阅中
        updateRecord.setBorrowTime(now);  // 借阅时间
        updateRecord.setDueTime(now.plusDays(30));  // 归还截止时间：30天后
        updateRecord.setUpdateTime(now);

        borrowRecordMapper.updateById(updateRecord);

        // 4. 减少图书可借数量
        Book updateBook = new Book();
        updateBook.setId(book.getId());
        updateBook.setAvailableCount(book.getAvailableCount() - 1);
        updateBook.setUpdateTime(now);

        bookMapper.updateById(updateBook);

        return Result.success("借阅申请已通过");
    }

    /**
     * 拒绝借阅申请
     * <p>
     * 将借阅状态改为3（已拒绝），并记录拒绝原因到备注字段。
     * </p>
     *
     * @param id     借阅记录ID
     * @param remark 拒绝原因
     * @return Result 操作结果
     */
    @Override
    public Result rejectBorrow(Long id, String remark) {
        // 查询借阅记录
        BorrowRecord record = borrowRecordMapper.selectById(id);
        if (record == null) {
            throw new BusinessException("借阅记录不存在");
        }
        if (record.getStatus() != 0) {
            throw new BusinessException("该记录不是待审核状态，无法拒绝");
        }

        // 更新状态为拒绝，记录拒绝原因
        BorrowRecord updateRecord = new BorrowRecord();
        updateRecord.setId(id);
        updateRecord.setStatus(3);  // 3-已拒绝
        updateRecord.setRemark(remark);
        updateRecord.setUpdateTime(LocalDateTime.now());

        borrowRecordMapper.updateById(updateRecord);

        return Result.success("已拒绝该借阅申请");
    }

    /**
     * 确认归还图书
     * <p>
     * 业务流程：
     * 1. 查询借阅记录并验证状态（必须为1-借阅中或4-已逾期）
     * 2. 更新借阅记录：状态改为2（已归还），设置实际归还时间
     * 3. 增加图书的可借数量
     * 使用@Transactional保证数据一致性。
     * </p>
     *
     * @param id 借阅记录ID
     * @return Result 操作结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result returnBook(Long id) {
        // 1. 查询借阅记录
        BorrowRecord record = borrowRecordMapper.selectById(id);
        if (record == null) {
            throw new BusinessException("借阅记录不存在");
        }
        // 状态必须为借阅中(1)或已逾期(4)才能归还
        if (record.getStatus() != 1 && record.getStatus() != 4) {
            throw new BusinessException("该记录状态不允许归还操作");
        }

        // 2. 更新借阅记录
        LocalDateTime now = LocalDateTime.now();
        BorrowRecord updateRecord = new BorrowRecord();
        updateRecord.setId(id);
        updateRecord.setStatus(2);  // 2-已归还
        updateRecord.setReturnTime(now);  // 实际归还时间
        updateRecord.setUpdateTime(now);

        borrowRecordMapper.updateById(updateRecord);

        // 3. 增加图书可借数量
        Book book = bookMapper.selectById(record.getBookId());
        if (book != null) {
            Book updateBook = new Book();
            updateBook.setId(book.getId());
            updateBook.setAvailableCount(book.getAvailableCount() + 1);
            updateBook.setUpdateTime(now);

            bookMapper.updateById(updateBook);
        }

        return Result.success("图书已确认归还");
    }

    /**
     * 用户申请归还
     * <p>
     * 简化处理：直接调用确认归还方法完成归还流程。
     * 如果需要审核流程，可以在此添加申请归还状态。
     * </p>
     *
     * @param id 借阅记录ID
     * @return Result 操作结果
     */
    @Override
    @Transactional(rollbackFor = Exception.class)
    public Result applyReturn(Long id) {
        // 简化处理：直接调用归还方法
        return returnBook(id);
    }

    /**
     * 标记逾期记录
     * <p>
     * 查找所有状态为1（借阅中）且已超过归还截止时间的记录，
     * 批量将状态更新为4（已逾期）。
     * 该方法通常由定时任务定期调用。
     * </p>
     *
     * @return Result 操作结果，包含标记的逾期记录数量
     */
    @Override
    public Result markOverdue() {
        // 获取当前时间
        LocalDateTime now = LocalDateTime.now();

        // 使用LambdaUpdateWrapper批量更新
        // 条件：状态为1（借阅中）且归还截止时间小于当前时间
        LambdaUpdateWrapper<BorrowRecord> updateWrapper = new LambdaUpdateWrapper<>();
        updateWrapper.eq(BorrowRecord::getStatus, 1)
                .lt(BorrowRecord::getDueTime, now)
                .set(BorrowRecord::getStatus, 4)  // 设置为已逾期
                .set(BorrowRecord::getUpdateTime, now);

        // 先统计需要更新的记录数
        LambdaQueryWrapper<BorrowRecord> countWrapper = new LambdaQueryWrapper<>();
        countWrapper.eq(BorrowRecord::getStatus, 1)
                .lt(BorrowRecord::getDueTime, now);
        Long overdueCount = borrowRecordMapper.selectCount(countWrapper);

        // 执行批量更新
        if (overdueCount > 0) {
            this.update(updateWrapper);
        }

        return Result.success("已标记" + overdueCount + "条逾期记录");
    }

    /**
     * 分页查询借阅记录（管理员用）
     * <p>
     * 调用BorrowRecordMapper的自定义分页SQL，关联查询用户名和图书名称，
     * 支持按用户ID、图书名称、借阅状态进行条件筛选。
     * </p>
     *
     * @param pageNum  当前页码
     * @param pageSize 每页数量
     * @param userId   用户ID（精确查询，可为null）
     * @param bookName 图书名称（模糊查询，可为null）
     * @param status   借阅状态（精确查询，可为null）
     * @return Result 包含分页数据
     */
    @Override
    public Result page(Integer pageNum, Integer pageSize, Long userId, String bookName, Integer status) {
        // 创建分页对象
        Page<BorrowRecord> page = new Page<>(pageNum, pageSize);

        // 调用自定义的分页查询方法
        IPage<BorrowRecord> recordPage = borrowRecordMapper.selectPageWithDetail(page, userId, bookName, status);

        return Result.success(recordPage);
    }

    /**
     * 查询我的借阅记录
     * <p>
     * 查询指定用户的所有借阅记录，通过自定义SQL关联查询图书名称，
     * 按创建时间倒序排列，支持分页。
     * </p>
     *
     * @param userId   用户ID
     * @param pageNum  当前页码
     * @param pageSize 每页数量
     * @return Result 包含分页数据
     */
    @Override
    public Result myBorrows(Long userId, Integer pageNum, Integer pageSize) {
        // 创建分页对象
        Page<BorrowRecord> page = new Page<>(pageNum, pageSize);

        // 调用自定义分页查询，只查指定用户的记录
        IPage<BorrowRecord> recordPage = borrowRecordMapper.selectPageWithDetail(page, userId, null, null);

        return Result.success(recordPage);
    }

    /**
     * 最近借阅记录
     * <p>
     * 查询最近N条借阅记录，关联用户名和图书名称，
     * 用于首页展示最新动态。
     * </p>
     *
     * @param limit 查询条数
     * @return Result 包含最近借阅记录列表
     */
    @Override
    public Result recentRecords(int limit) {
        // 调用自定义SQL查询最近借阅记录
        List<BorrowRecord> records = borrowRecordMapper.selectRecentRecords(limit);
        return Result.success(records);
    }

    /**
     * 删除借阅记录
     * <p>
     * 删除异常或已完结的借阅记录。
     * 只允许删除已归还(2)或已拒绝(3)状态的记录，防止误删正在进行中的借阅。
     * </p>
     *
     * @param id 借阅记录ID
     * @return Result 操作结果
     */
    @Override
    public Result deleteRecord(Long id) {
        // 查询记录
        BorrowRecord record = borrowRecordMapper.selectById(id);
        if (record == null) {
            throw new BusinessException("借阅记录不存在");
        }

        // 检查状态，只允许删除已完结的记录
        if (record.getStatus() == 0 || record.getStatus() == 1 || record.getStatus() == 4) {
            throw new BusinessException("该记录状态为进行中，无法删除");
        }

        // 执行删除
        borrowRecordMapper.deleteById(id);

        return Result.success("借阅记录删除成功");
    }
}
