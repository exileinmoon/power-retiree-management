package com.power.system.service;

/**
 * 认证服务。
 */
public interface AuthService {

    /**
     * 登录并签发 token。
     *
     * @param username 账号
     * @param password 明文密码
     * @return jwt token（不带 Bearer 前缀）
     */
    String login(String username, String password);
}

