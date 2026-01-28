package com.library.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.library.vo.ReservationVO;

/**
 * 预约服务接口
 */
public interface IReservationService {
    
    /**
     * 预约图书
     */
    void reserveBook(Long userId, Long bookId);
    
    /**
     * 取消预约
     */
    void cancelReservation(Long reservationId, Long userId);
    
    /**
     * 处理预约队列
     */
    void processReservationQueue(Long bookId);
    
    /**
     * 获取我的预约记录
     */
    IPage<ReservationVO> getMyReservations(Long userId, Integer page, Integer size);
    
    /**
     * 获取所有预约记录（管理员）
     */
    IPage<ReservationVO> getAllReservations(Integer page, Integer size, Long bookId, Integer status);
    
    /**
     * 获取预约详情
     */
    ReservationVO getReservationDetail(Long id);
}

