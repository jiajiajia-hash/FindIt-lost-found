package com.findit;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.transaction.annotation.EnableTransactionManagement;

@SpringBootApplication
@MapperScan("com.findit.mapper")
@EnableTransactionManagement
public class FindItApplication {

    public static void main(String[] args) {
        SpringApplication.run(FindItApplication.class, args);
    }
}
