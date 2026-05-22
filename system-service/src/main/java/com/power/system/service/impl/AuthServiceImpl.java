package com.power.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.power.common.exception.BusinessException;
import com.power.common.jwt.JwtProperties;
import com.power.common.jwt.JwtUtil;
import com.power.common.util.IdUtil;
import com.power.system.entity.SysLoginLog;
import com.power.system.entity.SysUser;
import com.power.system.mapper.SysLoginLogMapper;
import com.power.system.mapper.SysUserMapper;
import com.power.system.service.AuthService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import javax.servlet.http.HttpServletRequest;
import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.Map;

/**
 * 认证服务实现。
 */
@Service
public class AuthServiceImpl implements AuthService {

    private final SysUserMapper sysUserMapper;
    private final SysLoginLogMapper sysLoginLogMapper;
    private final PasswordEncoder passwordEncoder;
    private final JwtProperties jwtProperties;
    private final HttpServletRequest request;

    public AuthServiceImpl(SysUserMapper sysUserMapper,
                           SysLoginLogMapper sysLoginLogMapper,
                           PasswordEncoder passwordEncoder,
                           JwtProperties jwtProperties,
                           HttpServletRequest request) {
        this.sysUserMapper = sysUserMapper;
        this.sysLoginLogMapper = sysLoginLogMapper;
        this.passwordEncoder = passwordEncoder;
        this.jwtProperties = jwtProperties;
        this.request = request;
    }

    @Override
    public String login(String username, String password) {
        SysUser user = sysUserMapper.selectOne(new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getUsername, username)
                .eq(SysUser::getDeleted, 0)
                .last("limit 1"));
        if (user == null) {
            saveLoginLog(username, 0, "账号不存在");
            throw new BusinessException("账号或密码错误");
        }
        if (user.getStatus() != null && user.getStatus() == 0) {
            saveLoginLog(username, 0, "账号已停用");
            throw new BusinessException("账号已停用");
        }
        if (!passwordEncoder.matches(password, user.getPassword())) {
            saveLoginLog(username, 0, "密码错误");
            throw new BusinessException("账号或密码错误");
        }

        user.setLastLoginTime(LocalDateTime.now());
        sysUserMapper.updateById(user);
        saveLoginLog(username, 1, "登录成功");

        Map<String, Object> claims = new HashMap<>();
        claims.put("userId", user.getId());
        return JwtUtil.generateToken(user.getUsername(), claims, jwtProperties);
    }

    private void saveLoginLog(String username, int success, String msg) {
        SysLoginLog log = new SysLoginLog();
        log.setId(IdUtil.nextId());
        log.setUsername(username);
        log.setSuccess(success);
        log.setMsg(msg);
        log.setLoginTime(LocalDateTime.now());
        log.setIp(request.getRemoteAddr());
        log.setUserAgent(request.getHeader("User-Agent"));
        sysLoginLogMapper.insert(log);
    }
}

