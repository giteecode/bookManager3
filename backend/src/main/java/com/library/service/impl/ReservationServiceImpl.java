package com.library.service.impl;

import cn.hutool.core.bean.BeanUtil;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.library.common.BusinessException;
import com.library.common.Constants;
import com.library.entity.Book;
import com.library.entity.Reservation;
import com.library.entity.User;
import com.library.mapper.BookMapper;
import com.library.mapper.ReservationMapper;
import com.library.mapper.UserMapper;
import com.library.service.INotificationService;
import com.library.service.IReservationService;
import com.library.vo.ReservationVO;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class ReservationServiceImpl implements IReservationService {
    
    @Autowired
    private ReservationMapper reservationMapper;
    
    @Autowired
    private BookMapper bookMapper;
    
    @Autowired
    private UserMapper userMapper;
    
    @Autowired
    private INotificationService notificationService;
    
    @Transactional
    @Override
    public void reserveBook(Long userId, Long bookId) {
        Book book = bookMapper.selectById(bookId);
        if (book == null) {
            throw new BusinessException("图书不存在");
        }
        
        if (book.getAvailableQuantity() > 0) {
            throw new BusinessException("图书有库存，请直接借阅");
        }
        
        Reservation existReservation = reservationMapper.selectOne(new LambdaQueryWrapper<Reservation>()
                .eq(Reservation::getUserId, userId)
                .eq(Reservation::getBookId, bookId)
                .in(Reservation::getStatus, Constants.RESERVATION_STATUS_QUEUING, Constants.RESERVATION_STATUS_AVAILABLE));
        
        if (existReservation != null) {
            throw new BusinessException("您已预约该图书");
        }
        
        Long queueCount = reservationMapper.selectCount(new LambdaQueryWrapper<Reservation>()
                .eq(Reservation::getBookId, bookId)
                .eq(Reservation::getStatus, Constants.RESERVATION_STATUS_QUEUING));
        
        Reservation reservation = new Reservation();
        reservation.setUserId(userId);
        reservation.setBookId(bookId);
        reservation.setStatus(Constants.RESERVATION_STATUS_QUEUING);
        reservation.setQueuePosition(queueCount.intValue() + 1);
        reservation.setCreatedAt(LocalDateTime.now());
        reservation.setUpdatedAt(LocalDateTime.now());
        
        reservationMapper.insert(reservation);
    }
    
    @Transactional
    @Override
    public void cancelReservation(Long reservationId, Long userId) {
        Reservation reservation = reservationMapper.selectById(reservationId);
        if (reservation == null) {
            throw new BusinessException("预约记录不存在");
        }
        
        if (!reservation.getUserId().equals(userId)) {
            throw new BusinessException("无权取消此预约");
        }
        
        if (reservation.getStatus() != Constants.RESERVATION_STATUS_QUEUING) {
            throw new BusinessException("该预约无法取消");
        }
        
        reservation.setStatus(Constants.RESERVATION_STATUS_CANCELLED);
        reservation.setUpdatedAt(LocalDateTime.now());
        reservationMapper.updateById(reservation);
        
        // 更新后续队列位置
        List<Reservation> laterReservations = reservationMapper.selectList(new LambdaQueryWrapper<Reservation>()
                .eq(Reservation::getBookId, reservation.getBookId())
                .eq(Reservation::getStatus, Constants.RESERVATION_STATUS_QUEUING)
                .gt(Reservation::getQueuePosition, reservation.getQueuePosition()));
        
        for (Reservation later : laterReservations) {
            later.setQueuePosition(later.getQueuePosition() - 1);
            later.setUpdatedAt(LocalDateTime.now());
            reservationMapper.updateById(later);
        }
    }
    
    @Transactional
    @Override
    public void processReservationQueue(Long bookId) {
        Reservation firstReservation = reservationMapper.selectOne(new LambdaQueryWrapper<Reservation>()
                .eq(Reservation::getBookId, bookId)
                .eq(Reservation::getStatus, Constants.RESERVATION_STATUS_QUEUING)
                .orderByAsc(Reservation::getQueuePosition)
                .last("LIMIT 1"));
        
        if (firstReservation != null) {
            firstReservation.setStatus(Constants.RESERVATION_STATUS_AVAILABLE);
            firstReservation.setExpireTime(LocalDateTime.now().plusHours(Constants.RESERVATION_PRIORITY_HOURS));
            firstReservation.setUpdatedAt(LocalDateTime.now());
            reservationMapper.updateById(firstReservation);
            
            Book book = bookMapper.selectById(bookId);
            notificationService.createNotification(firstReservation.getUserId(), 
                    Constants.NOTIFICATION_TYPE_RESERVATION, 
                    "预约图书可借", 
                    "您预约的图书《" + book.getTitle() + "》已可借阅，请在48小时内借阅");
        }
    }
    
    @Override
    public IPage<ReservationVO> getMyReservations(Long userId, Integer page, Integer size) {
        Page<Reservation> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<Reservation> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Reservation::getUserId, userId);
        wrapper.orderByDesc(Reservation::getCreatedAt);
        
        IPage<Reservation> reservationPage = reservationMapper.selectPage(pageParam, wrapper);
        return reservationPage.convert(this::convertToVO);
    }
    
    @Override
    public IPage<ReservationVO> getAllReservations(Integer page, Integer size, Long bookId, Integer status) {
        Page<Reservation> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<Reservation> wrapper = new LambdaQueryWrapper<>();
        
        if (bookId != null) {
            wrapper.eq(Reservation::getBookId, bookId);
        }
        
        if (status != null) {
            wrapper.eq(Reservation::getStatus, status);
        }
        
        wrapper.orderByDesc(Reservation::getCreatedAt);
        IPage<Reservation> reservationPage = reservationMapper.selectPage(pageParam, wrapper);
        
        return reservationPage.convert(this::convertToVO);
    }
    
    @Override
    public ReservationVO getReservationDetail(Long id) {
        Reservation reservation = reservationMapper.selectById(id);
        if (reservation == null) {
            throw new BusinessException("预约记录不存在");
        }
        return convertToVO(reservation);
    }
    
    private ReservationVO convertToVO(Reservation reservation) {
        ReservationVO vo = new ReservationVO();
        BeanUtil.copyProperties(reservation, vo);
        
        User user = userMapper.selectById(reservation.getUserId());
        if (user != null) {
            vo.setUsername(user.getUsername());
            vo.setNickname(user.getNickname());
        }
        
        Book book = bookMapper.selectById(reservation.getBookId());
        if (book != null) {
            vo.setBookTitle(book.getTitle());
            vo.setBookCover(book.getCoverImage());
        }
        
        return vo;
    }
}

