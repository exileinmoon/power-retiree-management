package com.power.ai.dto;

import lombok.Data;

import java.math.BigDecimal;

@Data
public class QaLogUpdateRequest {
    private String answer;
    private String hitDocCode;
    private BigDecimal confidence;
}
