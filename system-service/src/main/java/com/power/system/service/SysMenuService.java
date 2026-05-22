package com.power.system.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.power.system.entity.SysMenu;
import com.power.system.vo.MenuTreeNode;

import java.util.List;
import java.util.Set;

/**
 * 菜单服务。
 */
public interface SysMenuService extends IService<SysMenu> {

    List<SysMenu> listAllEnabled();

    List<MenuTreeNode> buildMenuTree(List<SysMenu> menus, Long rootParentId);

    Set<String> getPermsByRoleIds(List<Long> roleIds);
}
