package com.power.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.power.common.util.StringUtil;
import com.power.system.entity.SysMenu;
import com.power.system.entity.SysRoleMenu;
import com.power.system.mapper.SysMenuMapper;
import com.power.system.mapper.SysRoleMenuMapper;
import com.power.system.service.SysMenuService;
import com.power.system.vo.MenuTreeNode;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * 菜单服务实现。
 */
@Service
public class SysMenuServiceImpl extends ServiceImpl<SysMenuMapper, SysMenu> implements SysMenuService {

    private final SysRoleMenuMapper sysRoleMenuMapper;

    public SysMenuServiceImpl(SysRoleMenuMapper sysRoleMenuMapper) {
        this.sysRoleMenuMapper = sysRoleMenuMapper;
    }

    @Override
    public List<SysMenu> listAllEnabled() {
        return this.list(new LambdaQueryWrapper<SysMenu>()
                .eq(SysMenu::getStatus, 1)
                .eq(SysMenu::getDeleted, 0)
                .orderByAsc(SysMenu::getSort)
                .orderByAsc(SysMenu::getId));
    }

    @Override
    public List<MenuTreeNode> buildMenuTree(List<SysMenu> menus, Long rootParentId) {
        if (menus == null) {
            return new ArrayList<>();
        }
        long root = rootParentId == null ? 0L : rootParentId;
        List<SysMenu> rootMenus = menus.stream()
                .filter(m -> m.getParentId() != null && m.getParentId().equals(root))
                .collect(Collectors.toList());

        List<MenuTreeNode> roots = new ArrayList<>();
        for (SysMenu m : rootMenus) {
            MenuTreeNode node = toNode(m);
            fillChildren(node, menus);
            roots.add(node);
        }
        return roots;
    }

    @Override
    public Set<String> getPermsByRoleIds(List<Long> roleIds) {
        if (roleIds == null || roleIds.isEmpty()) {
            return new HashSet<>();
        }
        List<SysRoleMenu> rms = sysRoleMenuMapper.selectList(new LambdaQueryWrapper<SysRoleMenu>().in(SysRoleMenu::getRoleId, roleIds));
        if (rms.isEmpty()) {
            return new HashSet<>();
        }
        List<Long> menuIds = rms.stream().map(SysRoleMenu::getMenuId).distinct().collect(Collectors.toList());
        List<SysMenu> menus = this.list(new LambdaQueryWrapper<SysMenu>().in(SysMenu::getId, menuIds).eq(SysMenu::getDeleted, 0).eq(SysMenu::getStatus, 1));
        Set<String> perms = new HashSet<>();
        for (SysMenu m : menus) {
            if (StringUtil.isNotBlank(m.getPerms())) {
                perms.add(m.getPerms().trim());
            }
        }
        return perms;
    }

    private void fillChildren(MenuTreeNode parent, List<SysMenu> all) {
        List<SysMenu> children = all.stream()
                .filter(m -> m.getParentId() != null && m.getParentId().equals(parent.getId()))
                .collect(Collectors.toList());
        for (SysMenu child : children) {
            MenuTreeNode childNode = toNode(child);
            fillChildren(childNode, all);
            parent.getChildren().add(childNode);
        }
    }

    private MenuTreeNode toNode(SysMenu m) {
        MenuTreeNode node = new MenuTreeNode();
        node.setId(m.getId());
        node.setParentId(m.getParentId());
        node.setMenuName(m.getMenuName());
        node.setType(m.getType());
        node.setPath(m.getPath());
        node.setComponent(m.getComponent());
        node.setPerms(m.getPerms());
        node.setIcon(m.getIcon());
        node.setSort(m.getSort());
        node.setStatus(m.getStatus());
        return node;
    }
}
