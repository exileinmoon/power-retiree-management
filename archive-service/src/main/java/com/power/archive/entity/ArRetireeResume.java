package com.power.archive.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 履历信息实体（含履历认定字段）。
 */
@Data
@TableName("ar_retiree_resume")
public class ArRetireeResume {

    @TableId
    private Long id;

    private Long retireeId;

    private LocalDate startDate;

    private LocalDate endDate;

    private String workUnit;

    private String postName;

    private String postLevel;

    private Integer isSpecialPost;

    private Integer recognizeStatus;

    private String recognizeBasis;

    private String evidenceType;

    private String evidenceNo;

    private Integer deleted;

    @TableField("create_time")
    private LocalDateTime createTime;

    @TableField("update_time")
    private LocalDateTime updateTime;
}

