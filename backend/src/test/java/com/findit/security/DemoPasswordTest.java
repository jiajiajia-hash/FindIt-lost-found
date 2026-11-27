package com.findit.security;

import org.junit.jupiter.api.Test;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import static org.junit.jupiter.api.Assertions.assertTrue;

/**
 * 验证演示 SQL 中的 BCrypt 哈希确实对应 README 中说明的演示密码。
 */
class DemoPasswordTest {

    private static final String HASH =
            "$2a$10$yrBrVNcnhMx9dOoyPjw60uFihb2T6ZlIRvLJLalmeS6jS6KTlLPfy";

    @Test
    void demoPasswordHashMatchesDocumentedPassword() {
        BCryptPasswordEncoder encoder = new BCryptPasswordEncoder();
        assertTrue(encoder.matches("123456", HASH),
                "演示数据中的 BCrypt 哈希与文档声明的密码不一致");
    }
}
