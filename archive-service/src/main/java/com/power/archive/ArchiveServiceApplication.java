package com.power.archive;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

/**
 * 档案管理服务启动类。
 */
@SpringBootApplication(scanBasePackages = "com.power")
@MapperScan("com.power.archive.mapper")
public class ArchiveServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(ArchiveServiceApplication.class, args);
    }
}

