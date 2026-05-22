package com.power.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.power.common.exception.BusinessException;
import com.power.common.util.IdUtil;
import com.power.common.util.StringUtil;
import com.power.system.entity.SysRole;
import com.power.system.entity.SysRoleMenu;
import com.power.system.mapper.SysRoleMapper;
import com.power.system.mapper.SysRoleMenuMapper;
import com.power.system.service.SysRoleService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

/**
 * 角色服务实现。
 */
@Service
public class SysRoleServiceImpl extends ServiceImpl<SysRoleMapper, SysRole> implements SysRoleService {

    private final SysRoleMenuMapper sysRoleMenuMapper;

    public SysRoleServiceImpl(SysRoleMenuMapper sysRoleMenuMapper) {
        this.sysRoleMenuMapper = sysRoleMenuMapper;
    }

    @Override
    public IPage<SysRole> pageRoles(long pageNum, long pageSize, String keyword) {
        LambdaQueryWrapper<SysRole> qw = new LambdaQueryWrapper<>();
        if (StringUtil.isNotBlank(keyword)) {
            qw.and(w -> w.like(SysRole::getRoleName, keyword).or().like(SysRole::getRoleCode, keyword));
        }
        qw.orderByDesc(SysRole::getCreateTime);
        return this.page(new Page<>(pageNum, pageSize), qw);
    }

    @Override
    public void createRole(SysRole role) {
        if (role == null || StringUtil.isBlank(role.getRoleCode()) || StringUtil.isBlank(role.getRoleName())) {
            throw new BusinessException("角色编码和名称不能为空");
        }
        boolean exists = this.count(new LambdaQueryWrapper<SysRole>().eq(SysRole::getRoleCode, role.getRoleCode())) > 0;
        if (exists) {
            throw new BusinessException("角色编码已存在");
        }
        if (role.getId() == null) {
            role.setId(IdUtil.nextId());
        }
        if (role.getStatus() == null) {
            role.setStatus(1);
        }
        if (role.getRoleLevel() == null) {
            role.setRoleLevel(3);
        }
        role.setDeleted(0);
        this.save(role);
    }

    @Override
    public void updateRole(SysRole role) {
        if (role == null || role.getId() == null) {
            throw new BusinessException("角色ID不能为空");
        }
        this.updateById(role);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void deleteRole(Long roleId) {
        if (roleId == null) {
            return;
        }
        this.removeById(roleId);
        sysRoleMenuMapper.delete(new LambdaQueryWrapper<SysRoleMenu>().eq(SysRoleMenu::getRoleId, roleId));
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void assignMenus(Long roleId, List<Long> menuIds) {
        if (roleId == null) {
            throw new BusinessException("角色ID不能为空");
        }
        sysRoleMenuMapper.delete(new LambdaQueryWrapper<SysRoleMenu>().eq(SysRoleMenu::getRoleId, roleId));
        if (menuIds == null || menuIds.isEmpty()) {
            return;
        }
        for (Long menuId : menuIds) {
            SysRoleMenu rm = new SysRoleMenu();
            rm.setId(IdUtil.nextId());
            rm.setRoleId(roleId);
            rm.setMenuId(menuId);
            sysRoleMenuMapper.insert(rm);
        }
    }
}

