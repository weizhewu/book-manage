package com.bookmanage.service;

import com.bookmanage.utils.Result;

/**
 * 仪表盘服务接口
 * <p>
 * 独立的服务接口（不继承IService），提供系统首页仪表盘所需的统计数据，
 * 包括图书总数、用户总数、借阅中数量、逾期数量以及最近借阅记录等。
 * </p>
 *
 * @author bookmanage
 */
public interface DashboardService {

    /**
     * 获取仪表盘统计数据
     * <p>
     * 返回一个Map，包含以下统计信息：
     * <ul>
     *     <li>bookCount: 图书总数</li>
     *     <li>userCount: 用户总数</li>
     *     <li>borrowCount: 当前借阅中数量（状态为1）</li>
     *     <li>overdueCount: 逾期数量（状态为4）</li>
     *     <li>recentBorrows: 最近5条借阅记录</li>
     * </ul>
     * </p>
     *
     * @return Result 包含统计数据的Map
     */
    Result getStatistics();
}
