package com.power.system.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 菜单/权限实体。
 */
@Data
@TableName("sys_menu")
public class SysMenu {

    @TableId
    private Long id;

    private Long parentId;

    private String menuName;

    private Integer type;

    private String path;

    private String component;

    private String perms;

    private String icon;

    private Integer sort;

    private Integer status;

    private Integer deleted;

    @TableField("create_time")
    private LocalDateTime createTime;

    @TableField("update_time")
    private LocalDateTime updateTime;
}

