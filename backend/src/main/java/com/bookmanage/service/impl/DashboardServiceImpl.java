package com.bookmanage.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.bookmanage.entity.Book;
import com.bookmanage.entity.BorrowRecord;
import com.bookmanage.entity.User;
import com.bookmanage.mapper.BookMapper;
import com.bookmanage.mapper.BorrowRecordMapper;
import com.bookmanage.mapper.UserMapper;
import com.bookmanage.service.DashboardService;
import com.bookmanage.utils.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 仪表盘服务实现类
 * <p>
 * 实现DashboardService接口，提供系统首页仪表盘所需的统计数据，
 * 包括图书总数、用户总数、借阅中数量、逾期数量以及最近借阅记录。
 * 该服务不继承IService，是独立的业务服务类。
 * </p>
 *
 * @author bookmanage
 */
@Service
public class DashboardServiceImpl implements DashboardService {

    /**
     * 注入图书Mapper，用于统计图书总数
     */
    @Autowired
    private BookMapper bookMapper;

    /**
     * 注入用户Mapper，用于统计用户总数
     */
    @Autowired
    private UserMapper userMapper;

    /**
     * 注入借阅记录Mapper，用于统计借阅和逾期数量以及查询最近记录
     */
    @Autowired
    private BorrowRecordMapper borrowRecordMapper;

    /**
     * 获取仪表盘统计数据
     * <p>
     * 汇总以下统计信息：
     * 1. bookCount - 图书总数：统计所有图书记录数
     * 2. userCount - 用户总数：统计所有用户记录数
     * 3. borrowCount - 当前借阅中数量：统计状态为1（借阅中）的借阅记录数
     * 4. overdueCount - 逾期数量：统计状态为4（已逾期）的借阅记录数
     * 5. recentBorrows - 最近5条借阅记录：关联查询用户名和图书名
     * </p>
     *
     * @return Result 包含统计数据的Map
     */
    @Override
    public Result getStatistics() {
        // 创建结果Map
        Map<String, Object> statistics = new HashMap<>(8);

        // 1. 统计图书总数
        Long bookCount = bookMapper.selectCount(null);
        statistics.put("bookCount", bookCount);

        // 2. 统计用户总数
        Long userCount = userMapper.selectCount(null);
        statistics.put("userCount", userCount);

        // 3. 统计当前借阅中数量（状态为1-借阅中）
        LambdaQueryWrapper<BorrowRecord> borrowWrapper = new LambdaQueryWrapper<>();
        borrowWrapper.eq(BorrowRecord::getStatus, 1);
        Long borrowCount = borrowRecordMapper.selectCount(borrowWrapper);
        statistics.put("borrowCount", borrowCount);

        // 4. 统计逾期数量（状态为4-已逾期）
        LambdaQueryWrapper<BorrowRecord> overdueWrapper = new LambdaQueryWrapper<>();
        overdueWrapper.eq(BorrowRecord::getStatus, 4);
        Long overdueCount = borrowRecordMapper.selectCount(overdueWrapper);
        statistics.put("overdueCount", overdueCount);

        // 5. 查询最近5条借阅记录（关联用户名和图书名）
        List<BorrowRecord> recentBorrows = borrowRecordMapper.selectRecentRecords(5);
        statistics.put("recentBorrows", recentBorrows);

        return Result.success(statistics);
    }
}
