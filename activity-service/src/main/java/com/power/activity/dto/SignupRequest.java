package com.power.activity.dto;

import lombok.Data;

import javax.validation.constraints.NotNull;

/**
 * 报名/签到请求。
 */
@Data
public class SignupRequest {

    @NotNull(message = "离退休职工ID不能为空")
    private Long retireeId;
}

