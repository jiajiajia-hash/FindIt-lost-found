package com.findit.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class LoginRequest {

    @NotBlank(message = "请输入用户名或邮箱")
    private String identifier;

    @NotBlank(message = "请输入密码")
    private String password;
}
