package com.library.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.library.entity.Notification;
import com.library.vo.ReservationVO;

/**
 * 通知服务接口
 */
public interface INotificationService {

    /**
     * 创建通知
     */
    void createNotification(Long userId, String type, String title, String content);

    /**
     * 获取我的通知
     */
    IPage<Notification> getMyNotifications(Long userId, Integer page, Integer size);

    /**
     *  标为已读
     */
    void markNotificationAsRead( Long id,Long userId);
}

