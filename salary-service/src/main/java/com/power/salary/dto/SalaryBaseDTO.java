package com.power.salary.dto;

import lombok.Data;

/**
 * 待遇核算基础信息（Feign 传输对象）。
 */
@Data
public class SalaryBaseDTO {

    private Long retireeId;

    private Integer specialPostFlag;

    private Integer seniorityYears;
}

