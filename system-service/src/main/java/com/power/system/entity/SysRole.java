package com.power.system.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 角色实体。
 */
@Data
@TableName("sys_role")
public class SysRole {

    @TableId
    private Long id;

    private String roleCode;

    private String roleName;

    private Integer roleLevel;

    private Integer status;

    private String remark;

    private Integer deleted;

    @TableField("create_time")
    private LocalDateTime createTime;

    @TableField("update_time")
    private LocalDateTime updateTime;
}

