package com.power.system.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 系统用户实体。
 */
@Data
@TableName("sys_user")
public class SysUser {

    @TableId
    private Long id;

    private String username;

    private String password;

    private String realName;

    private String phone;

    private String email;

    private Long deptId;

    @TableField("retiree_id")
    private Long retireeId;

    private Integer status;

    private LocalDateTime lastLoginTime;

    private Integer deleted;

    @TableField("create_time")
    private LocalDateTime createTime;

    @TableField("update_time")
    private LocalDateTime updateTime;
}
