package com.power.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.power.common.exception.BusinessException;
import com.power.common.util.IdUtil;
import com.power.common.util.StringUtil;
import com.power.system.entity.SysUser;
import com.power.system.entity.SysUserRole;
import com.power.system.mapper.SysUserMapper;
import com.power.system.mapper.SysUserRoleMapper;
import com.power.system.service.SysUserService;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 用户服务实现。
 */
@Service
public class SysUserServiceImpl extends ServiceImpl<SysUserMapper, SysUser> implements SysUserService {

    private final PasswordEncoder passwordEncoder;
    private final SysUserRoleMapper sysUserRoleMapper;

    public SysUserServiceImpl(PasswordEncoder passwordEncoder, SysUserRoleMapper sysUserRoleMapper) {
        this.passwordEncoder = passwordEncoder;
        this.sysUserRoleMapper = sysUserRoleMapper;
    }

    @Override
    public IPage<SysUser> pageUsers(long pageNum, long pageSize, String keyword) {
        LambdaQueryWrapper<SysUser> qw = new LambdaQueryWrapper<>();
        if (StringUtil.isNotBlank(keyword)) {
            qw.and(w -> w.like(SysUser::getUsername, keyword)
                    .or().like(SysUser::getRealName, keyword)
                    .or().like(SysUser::getPhone, keyword));
        }
        qw.orderByDesc(SysUser::getCreateTime);
        return this.page(new Page<>(pageNum, pageSize), qw);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void createUser(SysUser user, String rawPassword) {
        if (user == null || StringUtil.isBlank(user.getUsername())) {
            throw new BusinessException("账号不能为空");
        }
        boolean exists = this.count(new LambdaQueryWrapper<SysUser>().eq(SysUser::getUsername, user.getUsername())) > 0;
        if (exists) {
            throw new BusinessException("账号已存在");
        }
        if (user.getId() == null) {
            user.setId(IdUtil.nextId());
        }
        user.setPassword(passwordEncoder.encode(rawPassword == null ? "123456" : rawPassword));
        if (user.getStatus() == null) {
            user.setStatus(1);
        }
        user.setDeleted(0);
        this.save(user);
    }

    @Override
    public void updateUser(SysUser user) {
        if (user == null || user.getId() == null) {
            throw new BusinessException("用户ID不能为空");
        }
        user.setPassword(null);
        this.updateById(user);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteUser(Long userId) {
        if (userId == null) {
            return;
        }
        this.removeById(userId);
        sysUserRoleMapper.delete(new LambdaQueryWrapper<SysUserRole>().eq(SysUserRole::getUserId, userId));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void assignRoles(Long userId, List<Long> roleIds) {
        if (userId == null) {
            throw new BusinessException("用户ID不能为空");
        }
        sysUserRoleMapper.delete(new LambdaQueryWrapper<SysUserRole>().eq(SysUserRole::getUserId, userId));
        if (roleIds == null || roleIds.isEmpty()) {
            return;
        }
        for (Long roleId : roleIds) {
            SysUserRole ur = new SysUserRole();
            ur.setId(IdUtil.nextId());
            ur.setUserId(userId);
            ur.setRoleId(roleId);
            sysUserRoleMapper.insert(ur);
        }
    }
}

