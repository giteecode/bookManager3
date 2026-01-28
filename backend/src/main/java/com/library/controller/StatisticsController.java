package com.library.controller;

import com.library.common.Result;
import com.library.service.IStatisticsService;
import com.library.vo.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/statistics")
public class StatisticsController {
    
    @Autowired
    private IStatisticsService statisticsService;
    
    @GetMapping("/overview")
    public Result<StatisticsOverviewVO> getOverview() {
        return Result.success(statisticsService.getOverview());
    }
    
    @GetMapping("/borrow-trend")
    public Result<List<BorrowTrendVO>> getBorrowTrend(@RequestParam(defaultValue = "30") Integer days) {
        return Result.success(statisticsService.getBorrowTrend(days));
    }
    
    @GetMapping("/hot-books")
    public Result<List<HotBookVO>> getHotBooks() {
        return Result.success(statisticsService.getHotBooks());
    }
    
    @GetMapping("/active-users")
    public Result<List<ActiveUserVO>> getActiveUsers() {
        return Result.success(statisticsService.getActiveUsers());
    }
    
    @GetMapping("/category-distribution")
    public Result<List<CategoryStatisticsVO>> getCategoryDistribution() {
        return Result.success(statisticsService.getCategoryDistribution());
    }
}

