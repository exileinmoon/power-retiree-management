package com.power.system.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.power.system.entity.SysRole;

import java.util.List;

/**
 * 角色服务。
 */
public interface SysRoleService extends IService<SysRole> {

    IPage<SysRole> pageRoles(long pageNum, long pageSize, String keyword);

    void createRole(SysRole role);

    void updateRole(SysRole role);

    void deleteRole(Long roleId);

    void assignMenus(Long roleId, List<Long> menuIds);
}

