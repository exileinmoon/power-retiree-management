package com.power.salary.entity;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 待遇核算记录实体。
 */
@Data
@TableName("sa_salary_calc_record")
public class SaSalaryCalcRecord {

    @TableId
    private Long id;

    private Long retireeId;

    private String periodYyyymm;

    private BigDecimal baseAmount;

    private BigDecimal specialAmount;

    private BigDecimal totalAmount;

    private String calcDetail;

    private Integer status;

    @TableField("create_time")
    private LocalDateTime createTime;

    @TableField("update_time")
    private LocalDateTime updateTime;
}

