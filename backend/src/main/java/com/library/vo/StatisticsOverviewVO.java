package com.library.vo;

import lombok.Data;

@Data
public class StatisticsOverviewVO {
    private Long totalUsers;
    private Long totalBooks;
    private Long totalBorrows;
    private Long currentBorrows;
    private Long overdueCount;
    private Long reservationCount;
}

