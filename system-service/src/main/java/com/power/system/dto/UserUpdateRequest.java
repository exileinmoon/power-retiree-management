package com.power.system.dto;

import lombok.Data;

import javax.validation.constraints.Size;

/**
 * 修改用户请求。
 */
@Data
public class UserUpdateRequest {

    @Size(max = 50, message = "姓名长度不能超过50")
    private String realName;

    private String phone;
    private String email;
    private Long deptId;
    private Integer status;
}

