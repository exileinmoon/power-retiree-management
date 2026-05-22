package com.power.system.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.power.common.api.R;
import com.power.system.dto.IdsRequest;
import com.power.system.entity.SysRole;
import com.power.system.service.SysRoleService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

/**
 * 角色管理接口。
 */
@RestController
@RequestMapping("/roles")
public class RoleController {

    private final SysRoleService sysRoleService;

    public RoleController(SysRoleService sysRoleService) {
        this.sysRoleService = sysRoleService;
    }

    @GetMapping
    @PreAuthorize("hasAuthority('sys:role:query')")
    public R<IPage<SysRole>> page(@RequestParam(defaultValue = "1") long pageNum,
                                 @RequestParam(defaultValue = "10") long pageSize,
                                 @RequestParam(required = false) String keyword) {
        return R.ok(sysRoleService.pageRoles(pageNum, pageSize, keyword));
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('sys:role:query')")
    public R<SysRole> detail(@PathVariable Long id) {
        return R.ok(sysRoleService.getById(id));
    }

    @PostMapping
    @PreAuthorize("hasAuthority('sys:role:add')")
    public R<Void> create(@RequestBody SysRole role) {
        sysRoleService.createRole(role);
        return R.ok();
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('sys:role:edit')")
    public R<Void> update(@PathVariable Long id, @RequestBody SysRole role) {
        role.setId(id);
        sysRoleService.updateRole(role);
        return R.ok();
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('sys:role:delete')")
    public R<Void> delete(@PathVariable Long id) {
        sysRoleService.deleteRole(id);
        return R.ok();
    }

    @PutMapping("/{id}/menus")
    @PreAuthorize("hasAuthority('sys:role:grant')")
    public R<Void> assignMenus(@PathVariable Long id, @Validated @RequestBody IdsRequest req) {
        sysRoleService.assignMenus(id, req.getIds());
        return R.ok();
    }
}

