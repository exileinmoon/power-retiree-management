package com.power.system.vo;

import lombok.Data;

import java.util.List;

/**
 * 当前登录用户信息。
 */
@Data
public class MeResponse {

    private Long userId;

    private String username;

    private String realName;

    private Long retireeId;

    private List<String> roles;

    private List<String> perms;
}
