package com.power.ai.assistant.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;

@Data
public class SetApiKeyRequest {

    @NotBlank(message = "apiKey不能为空")
    private String apiKey;
}

