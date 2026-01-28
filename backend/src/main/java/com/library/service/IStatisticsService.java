package com.library.service;

import com.library.vo.*;

import java.util.List;

/**
 * 统计服务接口
 */
public interface IStatisticsService {
    
    /**
     * 获取统计概览
     */
    StatisticsOverviewVO getOverview();
    
    /**
     * 获取热门图书
     */
    List<HotBookVO> getHotBooks();
    
    /**
     * 获取活跃用户
     */
    List<ActiveUserVO> getActiveUsers();
    
    /**
     * 获取分类分布统计
     */
    List<CategoryStatisticsVO> getCategoryDistribution();
    
    /**
     * 获取借阅趋势
     */
    List<BorrowTrendVO> getBorrowTrend(Integer days);
    
    /**
     * 获取库存统计
     */
    List<CategoryStatisticsVO> getInventoryStatistics();
}

