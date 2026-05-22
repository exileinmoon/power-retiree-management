package com.power.salary.controller;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.power.common.api.R;
import com.power.common.util.IdUtil;
import com.power.salary.entity.SaSalaryRule;
import com.power.salary.service.SaSalaryRuleService;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import java.time.LocalDate;

/**
 * 待遇规则管理接口。
 */
@RestController
@RequestMapping("/rules")
@Validated
public class SalaryRuleController {

    private final SaSalaryRuleService ruleService;

    public SalaryRuleController(SaSalaryRuleService ruleService) {
        this.ruleService = ruleService;
    }

    @GetMapping
    public R<IPage<SaSalaryRule>> page(@RequestParam(defaultValue = "1") long pageNum,
                                       @RequestParam(defaultValue = "10") long pageSize,
                                       @RequestParam(required = false) String keyword,
                                       @RequestParam(required = false) Integer status) {
        return R.ok(ruleService.pageRules(pageNum, pageSize, keyword, status));
    }

    @GetMapping("/{id}")
    public R<SaSalaryRule> detail(@PathVariable Long id) {
        return R.ok(ruleService.getById(id));
    }

    @PostMapping
    public R<Void> create(@Valid @RequestBody SaSalaryRule rule) {
        if (rule.getId() == null) {
            rule.setId(IdUtil.nextId());
        }
        if (rule.getStatus() == null) {
            rule.setStatus(1);
        }
        if (rule.getSpecialPostFlag() == null) {
            rule.setSpecialPostFlag(0);
        }
        if (rule.getSeniorityYearsMin() == null) {
            rule.setSeniorityYearsMin(0);
        }
        if (rule.getSeniorityYearsMax() == null) {
            rule.setSeniorityYearsMax(100);
        }
        if (rule.getEffectiveDate() == null) {
            rule.setEffectiveDate(LocalDate.now());
        }
        ruleService.save(rule);
        ruleService.refreshCache();
        return R.ok();
    }

    @PutMapping("/{id}")
    public R<Void> update(@PathVariable Long id, @RequestBody SaSalaryRule rule) {
        rule.setId(id);
        ruleService.updateById(rule);
        ruleService.refreshCache();
        return R.ok();
    }

    @DeleteMapping("/{id}")
    public R<Void> delete(@PathVariable Long id) {
        ruleService.removeById(id);
        ruleService.refreshCache();
        return R.ok();
    }

    @PostMapping("/cache/refresh")
    public R<Void> refreshCache() {
        ruleService.refreshCache();
        return R.ok();
    }
}

