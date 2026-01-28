package com.library.vo;

import lombok.Data;

@Data
public class CategoryStatisticsVO {
    private Long categoryId;
    private String categoryName;
    private Long bookCount;
    private Long borrowCount;
}

