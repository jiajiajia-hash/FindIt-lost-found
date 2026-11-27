package com.findit.config;

import com.baomidou.mybatisplus.core.toolkit.Wrappers;
import com.findit.common.BizConstants;
import com.findit.entity.User;
import com.findit.mapper.UserMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.util.StringUtils;

/**
 * 受控的管理员初始化入口。
 * 不提供公开的管理员注册接口；仅在部署时通过环境变量提供凭据才会创建管理员。
 * 若用户名或邮箱已存在则不会提升权限，避免普通账号被意外提权。
 */
@Slf4j
@Component
@RequiredArgsConstructor
public class AdminBootstrapRunner implements ApplicationRunner {

    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;

    @Value("${ADMIN_EMAIL:}")
    private String adminEmail;

    @Value("${ADMIN_USERNAME:admin}")
    private String adminUsername;

    @Value("${ADMIN_PASSWORD:}")
    private String adminPassword;

    @Override
    public void run(ApplicationArguments args) {
        if (!StringUtils.hasText(adminEmail) && !StringUtils.hasText(adminPassword)) {
            return;
        }
        if (!StringUtils.hasText(adminEmail) || !StringUtils.hasText(adminPassword)) {
            log.warn("管理员初始化未执行：ADMIN_EMAIL 与 ADMIN_PASSWORD 必须同时提供。");
            return;
        }
        if (adminPassword.length() < 8) {
            log.warn("管理员初始化未执行：ADMIN_PASSWORD 至少需要 8 位。");
            return;
        }
        String username = StringUtils.hasText(adminUsername) ? adminUsername.trim() : "admin";
        Long existing = userMapper.selectCount(Wrappers.<User>lambdaQuery()
                .eq(User::getEmail, adminEmail.trim().toLowerCase())
                .or()
                .eq(User::getUsername, username));
        if (existing > 0) {
            log.info("管理员初始化跳过：邮箱或用户名已存在，系统不会自动提升既有账号权限。");
            return;
        }
        User admin = new User();
        admin.setUsername(username);
        admin.setEmail(adminEmail.trim().toLowerCase());
        admin.setNickname("平台管理员");
        admin.setPasswordHash(passwordEncoder.encode(adminPassword));
        admin.setRole(BizConstants.Role.ADMIN);
        admin.setStatus(1);
        admin.setDeleted(0);
        userMapper.insert(admin);
        log.info("已通过受控环境变量初始化管理员账号：{}", admin.getEmail());
    }
}
