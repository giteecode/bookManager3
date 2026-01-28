package com.library.common;

public class Constants {
    
    // 用户角色
    public static final String ROLE_ADMIN = "ADMIN";
    public static final String ROLE_USER = "USER";
    
    // 用户状态
    public static final int USER_STATUS_DISABLED = 0;
    public static final int USER_STATUS_ENABLED = 1;
    
    // 图书状态
    public static final int BOOK_STATUS_OFFLINE = 0;
    public static final int BOOK_STATUS_ONLINE = 1;
    
    // 借阅状态
    public static final int BORROW_STATUS_PENDING = 0;
    public static final int BORROW_STATUS_BORROWED = 1;
    public static final int BORROW_STATUS_RETURNED = 2;
    public static final int BORROW_STATUS_REJECTED = 3;
    
    // 预约状态
    public static final int RESERVATION_STATUS_QUEUING = 0;
    public static final int RESERVATION_STATUS_AVAILABLE = 1;
    public static final int RESERVATION_STATUS_CANCELLED = 2;
    public static final int RESERVATION_STATUS_COMPLETED = 3;
    
    // 通知类型
    public static final String NOTIFICATION_TYPE_RESERVATION = "RESERVATION";
    public static final String NOTIFICATION_TYPE_OVERDUE = "OVERDUE";
    public static final String NOTIFICATION_TYPE_AUDIT = "AUDIT";
    
    // 通知状态
    public static final int NOTIFICATION_UNREAD = 0;
    public static final int NOTIFICATION_READ = 1;
    
    // 借阅期限（天）
    public static final int BORROW_DAYS = 30;
    
    // 预约优先借阅期（小时）
    public static final int RESERVATION_PRIORITY_HOURS = 48;
    
    // 用户最大借阅数量
    public static final int MAX_BORROW_COUNT = 5;
    
    // JWT Token Header
    public static final String TOKEN_HEADER = "Authorization";
    public static final String TOKEN_PREFIX = "Bearer ";
}

