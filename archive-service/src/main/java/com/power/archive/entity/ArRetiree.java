package com.power.archive.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 离退休职工档案主表实体。
 */
@Data
@TableName("ar_retiree")
public class ArRetiree {

    @TableId
    private Long id;

    private String empNo;

    private String name;

    private Integer gender;

    private String idCard;

    private LocalDate birthDate;

    private String phone;

    private String address;

    private Integer retireType;

    private LocalDate retireDate;

    private String workUnit;

    private Integer postType;

    private Integer specialPostFlag;

    private Integer archiveStatus;

    private String remark;

    private Integer deleted;

    @TableField("create_time")
    private LocalDateTime createTime;

    @TableField("update_time")
    private LocalDateTime updateTime;
}

