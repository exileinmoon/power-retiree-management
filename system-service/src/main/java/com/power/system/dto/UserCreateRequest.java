package com.power.system.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;

/**
 * 新增用户请求。
 */
@Data
public class UserCreateRequest {

    @NotBlank(message = "账号不能为空")
    @Size(max = 50, message = "账号长度不能超过50")
    private String username;

    @NotBlank(message = "密码不能为空")
    private String password;

    private String realName;
    private String phone;
    private String email;
    private Long deptId;
    private Integer status;
}

