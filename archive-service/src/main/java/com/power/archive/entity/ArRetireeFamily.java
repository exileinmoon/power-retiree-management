package com.power.archive.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 家属信息实体。
 */
@Data
@TableName("ar_retiree_family")
public class ArRetireeFamily {

    @TableId
    private Long id;

    private Long retireeId;

    private String name;

    private String relation;

    private String idCard;

    private String phone;

    private Integer isDependant;

    private String remark;

    private Integer deleted;

    @TableField("create_time")
    private LocalDateTime createTime;

    @TableField("update_time")
    private LocalDateTime updateTime;
}

