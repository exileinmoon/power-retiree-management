package com.power.activity.dto;

import lombok.Data;

/**
 * 离退休职工简要信息（Feign 传输对象）。
 */
@Data
public class RetireeSimpleDTO {

    private Long id;
    private String empNo;
    private String name;
}

