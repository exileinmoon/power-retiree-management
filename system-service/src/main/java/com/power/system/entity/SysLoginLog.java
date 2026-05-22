package com.power.system.entity;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 登录日志实体（安全审计）。
 */
@Data
@TableName("sys_login_log")
public class SysLoginLog {

    @TableId
    private Long id;

    private String username;

    private String ip;

    private String userAgent;

    private Integer success;

    private String msg;

    private LocalDateTime loginTime;
}

