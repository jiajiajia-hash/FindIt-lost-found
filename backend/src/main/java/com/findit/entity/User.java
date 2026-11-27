package com.findit.entity;

import com.baomidou.mybatisplus.annotation.TableLogic;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;

import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = true)
@TableName("sys_user")
public class User extends BaseEntity {
    private String username;
    private String email;
    private String passwordHash;
    private String nickname;
    private String avatar;
    private String contact;
    private String role;
    private Integer status;
    private LocalDateTime lastLoginAt;

    @TableLogic
    private Integer deleted;
}
