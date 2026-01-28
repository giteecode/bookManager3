package com.library.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.library.entity.Notification;
import com.library.entity.Reservation;
import com.library.mapper.NotificationMapper;
import com.library.service.INotificationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class NotificationServiceImpl implements INotificationService {

    @Autowired
    private NotificationMapper notificationMapper;

    @Override
    public void createNotification(Long userId, String type, String title, String content) {
        Notification notification = new Notification();
        notification.setUserId(userId);
        notification.setType(type);
        notification.setTitle(title);
        notification.setContent(content);
        notification.setIsRead(0);
        notification.setCreatedAt(LocalDateTime.now());

        notificationMapper.insert(notification);
    }

    @Override
    public IPage<Notification> getMyNotifications(Long userId, Integer page, Integer size) {
        Page<Notification> pageParam = new Page<>(page, size);
        LambdaQueryWrapper<Notification> wrapper = new LambdaQueryWrapper<>();
        wrapper.eq(Notification::getUserId, userId);
        wrapper.orderByDesc(Notification::getCreatedAt);

        IPage<Notification> notifications = notificationMapper.selectPage(pageParam, wrapper);
        return notifications;
    }

    @Override
    public void markNotificationAsRead(Long id, Long userId) {
        Notification notification = notificationMapper.selectById(id);
        notification.setIsRead(1);
        notificationMapper.updateById(notification);
    }
}

