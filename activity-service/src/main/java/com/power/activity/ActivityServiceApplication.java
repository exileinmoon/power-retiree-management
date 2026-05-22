package com.power.activity;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.openfeign.EnableFeignClients;

/**
 * 活动服务启动类（第三优先级基础框架）。
 */
@SpringBootApplication(scanBasePackages = "com.power")
@MapperScan("com.power.activity.mapper")
@EnableFeignClients(basePackages = "com.power.activity.client")
public class ActivityServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(ActivityServiceApplication.class, args);
    }
}
