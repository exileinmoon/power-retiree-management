package com.power.salary.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.power.salary.entity.SaSalaryRule;

import java.time.LocalDate;
import java.util.List;

/**
 * 待遇规则服务。
 */
public interface SaSalaryRuleService extends IService<SaSalaryRule> {

    IPage<SaSalaryRule> pageRules(long pageNum, long pageSize, String keyword, Integer status);

    List<SaSalaryRule> listActive(LocalDate onDate, Integer specialPostFlag, Integer seniorityYears);

    void refreshCache();
}

