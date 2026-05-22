package com.power.system.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 用户-角色关联实体。
 */
@Data
@TableName("sys_user_role")
public class SysUserRole {

    @TableId
    private Long id;

    private Long userId;

    private Long roleId;

    @TableField("create_time")
    private LocalDateTime createTime;
}

