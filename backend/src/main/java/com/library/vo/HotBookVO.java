package com.library.vo;

import lombok.Data;

@Data
public class HotBookVO {
    private Long bookId;
    private String title;
    private String author;
    private String coverImage;
    private Integer borrowCount;
}

