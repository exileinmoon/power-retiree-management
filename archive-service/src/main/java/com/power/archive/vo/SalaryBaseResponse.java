package com.power.archive.vo;

import lombok.Data;

/**
 * 待遇核算基础信息（供其他服务内部调用）。
 */
@Data
public class SalaryBaseResponse {

    private Long retireeId;

    private Integer specialPostFlag;

    private Integer seniorityYears;
}

