package com.library.controller;

import com.library.common.Result;
import com.library.service.IStatisticsService;
import com.library.vo.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/statistics")
public class AdminStatisticsController {
    
    @Autowired
    private IStatisticsService statisticsService;
    
    @GetMapping("/inventory")
    public Result<List<CategoryStatisticsVO>> getInventoryStatistics() {
        return Result.success(statisticsService.getInventoryStatistics());
    }
    
    @GetMapping("/overdue")
    public Result<StatisticsOverviewVO> getOverdueStatistics() {
        return Result.success(statisticsService.getOverview());
    }
    
    @GetMapping("/daily")
    public Result<List<BorrowTrendVO>> getDailyStatistics(@RequestParam(defaultValue = "7") Integer days) {
        return Result.success(statisticsService.getBorrowTrend(days));
    }
}

