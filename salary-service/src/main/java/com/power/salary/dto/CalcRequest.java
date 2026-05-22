package com.power.salary.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;

/**
 * 发起核算请求。
 */
@Data
public class CalcRequest {

    @NotNull(message = "离退休职工ID不能为空")
    private Long retireeId;

    @NotBlank(message = "核算期不能为空（YYYYMM）")
    private String periodYyyymm;
}

