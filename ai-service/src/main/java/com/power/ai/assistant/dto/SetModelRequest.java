package com.power.ai.assistant.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;

@Data
public class SetModelRequest {

    @NotBlank(message = "model不能为空")
    private String model;
}

