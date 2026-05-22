package com.power.ai.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;

/**
 * 提问请求。
 */
@Data
public class AskRequest {

    @NotBlank(message = "问题不能为空")
    private String question;
}

