package com.power.archive.controller;

import com.power.archive.entity.ArRetireeFamily;
import com.power.archive.service.ArRetireeFamilyService;
import com.power.common.api.R;
import com.power.common.util.IdUtil;
import org.springframework.web.bind.annotation.*;

import java.util.List;

/**
 * 家属信息管理接口。
 */
@RestController
@RequestMapping("/retirees/{retireeId}/families")
public class RetireeFamilyController {

    private final ArRetireeFamilyService arRetireeFamilyService;

    public RetireeFamilyController(ArRetireeFamilyService arRetireeFamilyService) {
        this.arRetireeFamilyService = arRetireeFamilyService;
    }

    @GetMapping
    public R<List<ArRetireeFamily>> list(@PathVariable Long retireeId) {
        return R.ok(arRetireeFamilyService.listByRetireeId(retireeId));
    }

    @PostMapping
    public R<Void> add(@PathVariable Long retireeId, @RequestBody ArRetireeFamily family) {
        family.setRetireeId(retireeId);
        if (family.getId() == null) {
            family.setId(IdUtil.nextId());
        }
        arRetireeFamilyService.addFamily(family);
        return R.ok();
    }

    @PutMapping("/{familyId}")
    public R<Void> update(@PathVariable Long retireeId, @PathVariable Long familyId, @RequestBody ArRetireeFamily family) {
        family.setId(familyId);
        family.setRetireeId(retireeId);
        arRetireeFamilyService.updateFamily(family);
        return R.ok();
    }

    @DeleteMapping("/{familyId}")
    public R<Void> delete(@PathVariable Long retireeId, @PathVariable Long familyId) {
        arRetireeFamilyService.deleteFamily(familyId);
        return R.ok();
    }
}
