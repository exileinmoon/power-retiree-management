package com.power.system.security;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.power.common.util.StringUtil;
import com.power.system.entity.SysRole;
import com.power.system.entity.SysUser;
import com.power.system.entity.SysUserRole;
import com.power.system.mapper.SysRoleMapper;
import com.power.system.mapper.SysUserRoleMapper;
import com.power.system.service.SysMenuService;
import com.power.system.mapper.SysUserMapper;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 统一从数据库加载用户、角色、权限。
 */
@Service
public class SecurityUserDetailsService implements UserDetailsService {

    private final SysUserMapper sysUserMapper;
    private final SysUserRoleMapper sysUserRoleMapper;
    private final SysRoleMapper sysRoleMapper;
    private final SysMenuService sysMenuService;

    public SecurityUserDetailsService(SysUserMapper sysUserMapper,
                                     SysUserRoleMapper sysUserRoleMapper,
                                     SysRoleMapper sysRoleMapper,
                                     SysMenuService sysMenuService) {
        this.sysUserMapper = sysUserMapper;
        this.sysUserRoleMapper = sysUserRoleMapper;
        this.sysRoleMapper = sysRoleMapper;
        this.sysMenuService = sysMenuService;
    }

    @Override
    public UserDetails loadUserByUsername(String username) throws UsernameNotFoundException {
        if (StringUtil.isBlank(username)) {
            throw new UsernameNotFoundException("账号不能为空");
        }
        SysUser user = sysUserMapper.selectOne(new LambdaQueryWrapper<SysUser>()
                .eq(SysUser::getUsername, username)
                .eq(SysUser::getDeleted, 0)
                .last("limit 1"));
        if (user == null) {
            throw new UsernameNotFoundException("账号不存在");
        }
        if (user.getStatus() != null && user.getStatus() == 0) {
            throw new UsernameNotFoundException("账号已停用");
        }

        List<SysUserRole> urs = sysUserRoleMapper.selectList(new LambdaQueryWrapper<SysUserRole>().eq(SysUserRole::getUserId, user.getId()));
        List<Long> roleIds = urs.stream().map(SysUserRole::getRoleId).distinct().collect(Collectors.toList());

        Set<String> perms = sysMenuService.getPermsByRoleIds(roleIds);
        Set<String> roleCodes = new HashSet<>();
        if (!roleIds.isEmpty()) {
            List<SysRole> roles = sysRoleMapper.selectList(new LambdaQueryWrapper<SysRole>().in(SysRole::getId, roleIds).eq(SysRole::getDeleted, 0).eq(SysRole::getStatus, 1));
            for (SysRole r : roles) {
                if (StringUtil.isNotBlank(r.getRoleCode())) {
                    roleCodes.add(r.getRoleCode().trim());
                }
            }
        }

        List<GrantedAuthority> authorities = new ArrayList<>();
        for (String roleCode : roleCodes) {
            authorities.add(new SimpleGrantedAuthority("ROLE_" + roleCode));
        }
        for (String perm : perms) {
            authorities.add(new SimpleGrantedAuthority(perm));
        }

        return new SecurityUser(user.getId(), user.getUsername(), user.getPassword(), true, authorities);
    }
}

