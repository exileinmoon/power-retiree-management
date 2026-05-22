package com.power.system.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.power.common.api.R;
import com.power.system.dto.IdsRequest;
import com.power.system.dto.UserCreateRequest;
import com.power.system.dto.UserUpdateRequest;
import com.power.system.entity.SysUser;
import com.power.system.service.SysUserService;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 用户管理接口。
 */
@RestController
@RequestMapping("/users")
public class UserController {

    private final SysUserService sysUserService;

    public UserController(SysUserService sysUserService) {
        this.sysUserService = sysUserService;
    }

    @GetMapping
    @PreAuthorize("hasAuthority('sys:user:query')")
    public R<IPage<SysUser>> page(@RequestParam(defaultValue = "1") long pageNum,
                                 @RequestParam(defaultValue = "10") long pageSize,
                                 @RequestParam(required = false) String keyword) {
        IPage<SysUser> page = sysUserService.pageUsers(pageNum, pageSize, keyword);
        for (SysUser u : page.getRecords()) {
            u.setPassword(null);
        }
        return R.ok(page);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAuthority('sys:user:query')")
    public R<SysUser> detail(@PathVariable Long id) {
        SysUser user = sysUserService.getById(id);
        if (user != null) {
            user.setPassword(null);
        }
        return R.ok(user);
    }

    @PostMapping
    @PreAuthorize("hasAuthority('sys:user:add')")
    public R<Void> create(@Validated @RequestBody UserCreateRequest req) {
        SysUser user = new SysUser();
        user.setUsername(req.getUsername());
        user.setRealName(req.getRealName());
        user.setPhone(req.getPhone());
        user.setEmail(req.getEmail());
        user.setDeptId(req.getDeptId());
        user.setStatus(req.getStatus());
        sysUserService.createUser(user, req.getPassword());
        return R.ok();
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('sys:user:edit')")
    public R<Void> update(@PathVariable Long id, @Validated @RequestBody UserUpdateRequest req) {
        SysUser user = new SysUser();
        user.setId(id);
        user.setRealName(req.getRealName());
        user.setPhone(req.getPhone());
        user.setEmail(req.getEmail());
        user.setDeptId(req.getDeptId());
        user.setStatus(req.getStatus());
        sysUserService.updateUser(user);
        return R.ok();
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('sys:user:delete')")
    public R<Void> delete(@PathVariable Long id) {
        sysUserService.deleteUser(id);
        return R.ok();
    }

    @PutMapping("/{id}/roles")
    @PreAuthorize("hasAuthority('sys:user:grant')")
    public R<Void> assignRoles(@PathVariable Long id, @Validated @RequestBody IdsRequest req) {
        List<Long> roleIds = req.getIds();
        sysUserService.assignRoles(id, roleIds);
        return R.ok();
    }
}

