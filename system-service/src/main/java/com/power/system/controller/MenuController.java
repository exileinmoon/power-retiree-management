package com.power.system.controller;

import com.power.common.api.R;
import com.power.common.util.IdUtil;
import com.power.system.entity.SysMenu;
import com.power.system.service.SysMenuService;
import com.power.system.vo.MenuTreeNode;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 菜单管理接口。
 */
@RestController
@RequestMapping("/menus")
public class MenuController {

    private final SysMenuService sysMenuService;

    public MenuController(SysMenuService sysMenuService) {
        this.sysMenuService = sysMenuService;
    }

    @GetMapping
    @PreAuthorize("hasAuthority('sys:menu:query')")
    public R<List<SysMenu>> list() {
        return R.ok(sysMenuService.listAllEnabled());
    }

    @GetMapping("/tree")
    @PreAuthorize("hasAuthority('sys:menu:query')")
    public R<List<MenuTreeNode>> tree() {
        List<SysMenu> all = sysMenuService.listAllEnabled();
        return R.ok(sysMenuService.buildMenuTree(all, 0L));
    }

    @PostMapping
    @PreAuthorize("hasAuthority('sys:menu:add')")
    public R<Void> create(@RequestBody SysMenu menu) {
        if (menu.getId() == null) {
            menu.setId(IdUtil.nextId());
        }
        if (menu.getStatus() == null) {
            menu.setStatus(1);
        }
        if (menu.getDeleted() == null) {
            menu.setDeleted(0);
        }
        sysMenuService.save(menu);
        return R.ok();
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('sys:menu:edit')")
    public R<Void> update(@PathVariable Long id, @RequestBody SysMenu menu) {
        menu.setId(id);
        sysMenuService.updateById(menu);
        return R.ok();
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('sys:menu:delete')")
    public R<Void> delete(@PathVariable Long id) {
        sysMenuService.removeById(id);
        return R.ok();
    }
}
