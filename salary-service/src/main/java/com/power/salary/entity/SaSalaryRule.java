package com.power.salary.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 待遇核算规则实体。
 */
@Data
@TableName("sa_salary_rule")
public class SaSalaryRule {

    @TableId
    private Long id;

    private String ruleCode;

    private String ruleName;

    private BigDecimal baseAmount;

    private Integer specialPostFlag;

    private BigDecimal specialCoefficient;

    private Integer seniorityYearsMin;

    private Integer seniorityYearsMax;

    private LocalDate effectiveDate;

    private LocalDate expireDate;

    private Integer status;

    private String remark;

    @TableField("create_time")
    private LocalDateTime createTime;

    @TableField("update_time")
    private LocalDateTime updateTime;
}

