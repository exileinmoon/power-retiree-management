package com.power.ai.vo;

import lombok.Data;

/**
 * 提问响应。
 */
@Data
public class AskResponse {

    private String answer;

    private String hitDocCode;

    private Double confidence;
}

