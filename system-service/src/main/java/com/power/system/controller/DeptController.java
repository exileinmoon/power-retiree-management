package com.power.system.controller;

import com.power.common.api.R;
import com.power.common.util.IdUtil;
import com.power.system.entity.SysDept;
import com.power.system.service.SysDeptService;
import com.power.system.vo.DeptTreeNode;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 部门管理接口。
 */
@RestController
@RequestMapping("/depts")
public class DeptController {

    private final SysDeptService sysDeptService;

    public DeptController(SysDeptService sysDeptService) {
        this.sysDeptService = sysDeptService;
    }

    @GetMapping
    @PreAuthorize("hasAuthority('sys:dept:query')")
    public R<List<SysDept>> list() {
        return R.ok(sysDeptService.listAllEnabled());
    }

    @GetMapping("/tree")
    @PreAuthorize("hasAuthority('sys:dept:query')")
    public R<List<DeptTreeNode>> tree() {
        List<SysDept> all = sysDeptService.listAllEnabled();
        return R.ok(sysDeptService.buildDeptTree(all, 0L));
    }

    @PostMapping
    @PreAuthorize("hasAuthority('sys:dept:add')")
    public R<Void> create(@RequestBody SysDept dept) {
        if (dept.getId() == null) {
            dept.setId(IdUtil.nextId());
        }
        if (dept.getStatus() == null) {
            dept.setStatus(1);
        }
        if (dept.getDeleted() == null) {
            dept.setDeleted(0);
        }
        if (dept.getParentId() == null) {
            dept.setParentId(0L);
        }
        sysDeptService.save(dept);
        return R.ok();
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAuthority('sys:dept:edit')")
    public R<Void> update(@PathVariable Long id, @RequestBody SysDept dept) {
        dept.setId(id);
        sysDeptService.updateById(dept);
        return R.ok();
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAuthority('sys:dept:delete')")
    public R<Void> delete(@PathVariable Long id) {
        sysDeptService.removeById(id);
        return R.ok();
    }
}

