package com.findit.vo;

import lombok.Data;

import java.time.LocalDateTime;

@Data
public class AdminUserVO {
    private Long id;
    private String username;
    private String email;
    private String nickname;
    private String avatar;
    private String contact;
    private String role;
    private Integer status;
    private LocalDateTime lastLoginAt;
    private LocalDateTime createdAt;
    private long lostCount;
    private long foundCount;
}
