package com.power.system.vo;

import lombok.Data;

/**
 * 登录响应数据。
 */
@Data
public class LoginResponse {

    private String token;
    private String tokenType = "Bearer";
}

