package com.library.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.library.common.Constants;
import com.library.entity.*;
import com.library.mapper.*;
import com.library.service.IStatisticsService;
import com.library.vo.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class StatisticsServiceImpl implements IStatisticsService {
    
    @Autowired
    private UserMapper userMapper;
    
    @Autowired
    private BookMapper bookMapper;
    
    @Autowired
    private BorrowRecordMapper borrowRecordMapper;
    
    @Autowired
    private ReservationMapper reservationMapper;
    
    @Autowired
    private CategoryMapper categoryMapper;
    
    @Override
    public StatisticsOverviewVO getOverview() {
        StatisticsOverviewVO vo = new StatisticsOverviewVO();
        vo.setTotalUsers(userMapper.selectCount(null));
        vo.setTotalBooks(bookMapper.selectCount(null));
        vo.setTotalBorrows(borrowRecordMapper.selectCount(null));
        vo.setCurrentBorrows(borrowRecordMapper.selectCount(new LambdaQueryWrapper<BorrowRecord>()
                .eq(BorrowRecord::getStatus, Constants.BORROW_STATUS_BORROWED)));
        vo.setOverdueCount(borrowRecordMapper.selectCount(new LambdaQueryWrapper<BorrowRecord>()
                .eq(BorrowRecord::getStatus, Constants.BORROW_STATUS_BORROWED)
                .gt(BorrowRecord::getOverdueDays, 0)));
        vo.setReservationCount(reservationMapper.selectCount(new LambdaQueryWrapper<Reservation>()
                .eq(Reservation::getStatus, Constants.RESERVATION_STATUS_QUEUING)));
        
        return vo;
    }
    
    @Override
    public List<HotBookVO> getHotBooks() {
        List<Book> books = bookMapper.selectList(new LambdaQueryWrapper<Book>()
                .orderByDesc(Book::getBorrowCount)
                .last("LIMIT 10"));
        
        List<HotBookVO> result = books.stream().map(book -> {
            HotBookVO vo = new HotBookVO();
            vo.setBookId(book.getId());
            vo.setTitle(book.getTitle());
            vo.setAuthor(book.getAuthor());
            vo.setCoverImage(book.getCoverImage());
            vo.setBorrowCount(book.getBorrowCount());
            return vo;
        }).collect(Collectors.toList());
        
        return result;
    }
    
    @Override
    public List<ActiveUserVO> getActiveUsers() {
        // 统计每个用户的借阅次数
        List<BorrowRecord> allBorrows = borrowRecordMapper.selectList(new LambdaQueryWrapper<BorrowRecord>()
                .in(BorrowRecord::getStatus, Constants.BORROW_STATUS_BORROWED, Constants.BORROW_STATUS_RETURNED));
        
        Map<Long, Long> userBorrowCount = new HashMap<>();
        for (BorrowRecord record : allBorrows) {
            userBorrowCount.put(record.getUserId(), 
                    userBorrowCount.getOrDefault(record.getUserId(), 0L) + 1);
        }
        
        List<ActiveUserVO> result = userBorrowCount.entrySet().stream()
                .sorted((e1, e2) -> e2.getValue().compareTo(e1.getValue()))
                .limit(10)
                .map(entry -> {
                    User user = userMapper.selectById(entry.getKey());
                    ActiveUserVO vo = new ActiveUserVO();
                    vo.setUserId(user.getId());
                    vo.setUsername(user.getUsername());
                    vo.setNickname(user.getNickname());
                    vo.setAvatar(user.getAvatar());
                    vo.setBorrowCount(entry.getValue());
                    return vo;
                }).collect(Collectors.toList());
        
        return result;
    }
    
    @Override
    public List<CategoryStatisticsVO> getCategoryDistribution() {
        List<Category> categories = categoryMapper.selectList(null);
        List<Book> books = bookMapper.selectList(null);
        
        Map<Long, Long> categoryBookCount = new HashMap<>();
        Map<Long, Long> categoryBorrowCount = new HashMap<>();
        
        for (Book book : books) {
            categoryBookCount.put(book.getCategoryId(), 
                    categoryBookCount.getOrDefault(book.getCategoryId(), 0L) + 1);
            categoryBorrowCount.put(book.getCategoryId(), 
                    categoryBorrowCount.getOrDefault(book.getCategoryId(), 0L) + book.getBorrowCount());
        }
        
        return categories.stream().map(category -> {
            CategoryStatisticsVO vo = new CategoryStatisticsVO();
            vo.setCategoryId(category.getId());
            vo.setCategoryName(category.getName());
            vo.setBookCount(categoryBookCount.getOrDefault(category.getId(), 0L));
            vo.setBorrowCount(categoryBorrowCount.getOrDefault(category.getId(), 0L));
            return vo;
        }).collect(Collectors.toList());
    }
    
    @Override
    public List<BorrowTrendVO> getBorrowTrend(Integer days) {
        LocalDateTime startDate = LocalDateTime.now().minusDays(days);
        
        List<BorrowRecord> records = borrowRecordMapper.selectList(new LambdaQueryWrapper<BorrowRecord>()
                .ge(BorrowRecord::getBorrowDate, startDate));
        
        Map<String, Long> dailyCount = new HashMap<>();
        
        for (BorrowRecord record : records) {
            String date = record.getBorrowDate().toLocalDate().toString();
            dailyCount.put(date, dailyCount.getOrDefault(date, 0L) + 1);
        }
        
        List<BorrowTrendVO> result = new ArrayList<>();
        LocalDate currentDate = startDate.toLocalDate();
        LocalDate endDate = LocalDate.now();
        
        while (!currentDate.isAfter(endDate)) {
            BorrowTrendVO vo = new BorrowTrendVO();
            vo.setDate(currentDate.toString());
            vo.setCount(dailyCount.getOrDefault(currentDate.toString(), 0L));
            result.add(vo);
            currentDate = currentDate.plusDays(1);
        }
        
        return result;
    }
    
    @Override
    public List<CategoryStatisticsVO> getInventoryStatistics() {
        List<Category> categories = categoryMapper.selectList(null);
        List<Book> books = bookMapper.selectList(null);
        
        Map<Long, Integer> categoryTotalQty = new HashMap<>();
        Map<Long, Integer> categoryAvailableQty = new HashMap<>();
        
        for (Book book : books) {
            categoryTotalQty.put(book.getCategoryId(), 
                    categoryTotalQty.getOrDefault(book.getCategoryId(), 0) + book.getTotalQuantity());
            categoryAvailableQty.put(book.getCategoryId(), 
                    categoryAvailableQty.getOrDefault(book.getCategoryId(), 0) + book.getAvailableQuantity());
        }
        
        return categories.stream().map(category -> {
            CategoryStatisticsVO vo = new CategoryStatisticsVO();
            vo.setCategoryId(category.getId());
            vo.setCategoryName(category.getName());
            vo.setBookCount((long) categoryTotalQty.getOrDefault(category.getId(), 0));
            vo.setBorrowCount((long) (categoryTotalQty.getOrDefault(category.getId(), 0) - 
                    categoryAvailableQty.getOrDefault(category.getId(), 0)));
            return vo;
        }).collect(Collectors.toList());
    }
}

