package com.library.vo;

import lombok.Data;

@Data
public class ActiveUserVO {
    private Long userId;
    private String username;
    private String nickname;
    private String avatar;
    private Long borrowCount;
}

