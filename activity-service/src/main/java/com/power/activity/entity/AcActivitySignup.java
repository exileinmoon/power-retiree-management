package com.power.activity.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 活动报名实体。
 */
@Data
@TableName("ac_activity_signup")
public class AcActivitySignup {

    @TableId
    private Long id;

    private Long activityId;

    private Long retireeId;

    private Integer status;

    private String remark;

    @TableField("create_time")
    private LocalDateTime createTime;
}

