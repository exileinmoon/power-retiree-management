package com.power.system.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 部门实体。
 */
@Data
@TableName("sys_dept")
public class SysDept {

    @TableId
    private Long id;

    private Long parentId;

    private String deptName;

    private String leader;

    private String phone;

    private Integer sort;

    private Integer status;

    private Integer deleted;

    @TableField("create_time")
    private LocalDateTime createTime;

    @TableField("update_time")
    private LocalDateTime updateTime;
}

