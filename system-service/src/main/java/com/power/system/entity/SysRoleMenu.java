package com.power.system.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 角色-菜单关联实体。
 */
@Data
@TableName("sys_role_menu")
public class SysRoleMenu {

    @TableId
    private Long id;

    private Long roleId;

    private Long menuId;

    @TableField("create_time")
    private LocalDateTime createTime;
}

