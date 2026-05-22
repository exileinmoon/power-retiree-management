package com.power.system.controller;

import com.power.common.api.R;
import com.power.common.constant.SecurityConstants;
import com.power.system.dto.LoginRequest;
import com.power.system.entity.SysUser;
import com.power.system.mapper.SysUserMapper;
import com.power.system.service.AuthService;
import com.power.system.vo.LoginResponse;
import com.power.system.vo.MeResponse;
import org.springframework.util.StringUtils;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.ArrayList;
import java.util.List;

/**
 * 认证接口。
 */
@RestController
@RequestMapping("/auth")
public class AuthController {

    private final AuthService authService;
    private final SysUserMapper sysUserMapper;

    public AuthController(AuthService authService, SysUserMapper sysUserMapper) {
        this.authService = authService;
        this.sysUserMapper = sysUserMapper;
    }

    @PostMapping("/login")
    public R<LoginResponse> login(@Validated @RequestBody LoginRequest request) {
        String token = authService.login(request.getUsername(), request.getPassword());
        LoginResponse resp = new LoginResponse();
        resp.setToken(SecurityConstants.TOKEN_PREFIX + token);
        return R.ok(resp);
    }

    @GetMapping("/me")
    public R<MeResponse> me() {
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        String username = authentication == null ? null : authentication.getName();

        List<String> perms = new ArrayList<>();
        List<String> roles = new ArrayList<>();
        if (authentication != null && authentication.getAuthorities() != null) {
            for (GrantedAuthority a : authentication.getAuthorities()) {
                String v = a.getAuthority();
                if (v == null) {
                    continue;
                }
                if (v.startsWith("ROLE_")) {
                    String roleCode = v.substring("ROLE_".length());
                    if (StringUtils.hasText(roleCode)) {
                        roles.add(roleCode);
                    }
                    continue;
                }
                perms.add(v);
            }
        }

        SysUser user = null;
        if (StringUtils.hasText(username)) {
            user = sysUserMapper.selectOne(new com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper<SysUser>()
                    .eq(SysUser::getUsername, username)
                    .eq(SysUser::getDeleted, 0)
                    .last("limit 1"));
        }

        MeResponse resp = new MeResponse();
        resp.setUserId(user == null ? null : user.getId());
        resp.setUsername(username);
        resp.setRealName(user == null ? null : user.getRealName());
        resp.setRetireeId(user == null ? null : user.getRetireeId());
        resp.setRoles(roles);
        resp.setPerms(perms);
        return R.ok(resp);
    }
}
