package com.power.salary.service.impl;

import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.power.common.util.StringUtil;
import com.power.salary.entity.SaSalaryRule;
import com.power.salary.mapper.SaSalaryRuleMapper;
import com.power.salary.service.SaSalaryRuleService;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * 待遇规则服务实现（含 Redis 缓存）。
 */
@Service
public class SaSalaryRuleServiceImpl extends ServiceImpl<SaSalaryRuleMapper, SaSalaryRule> implements SaSalaryRuleService {

    private static final String CACHE_KEY_ALL_ACTIVE = "salary:rules:active:all";

    private final StringRedisTemplate stringRedisTemplate;

    public SaSalaryRuleServiceImpl(StringRedisTemplate stringRedisTemplate) {
        this.stringRedisTemplate = stringRedisTemplate;
    }

    @Override
    public IPage<SaSalaryRule> pageRules(long pageNum, long pageSize, String keyword, Integer status) {
        LambdaQueryWrapper<SaSalaryRule> qw = new LambdaQueryWrapper<>();
        if (StringUtil.isNotBlank(keyword)) {
            qw.and(w -> w.like(SaSalaryRule::getRuleName, keyword).or().like(SaSalaryRule::getRuleCode, keyword));
        }
        if (status != null) {
            qw.eq(SaSalaryRule::getStatus, status);
        }
        qw.orderByDesc(SaSalaryRule::getEffectiveDate).orderByDesc(SaSalaryRule::getCreateTime);
        return this.page(new Page<>(pageNum, pageSize), qw);
    }

    @Override
    public List<SaSalaryRule> listActive(LocalDate onDate, Integer specialPostFlag, Integer seniorityYears) {
        LocalDate date = onDate == null ? LocalDate.now() : onDate;
        int sp = specialPostFlag == null ? 0 : specialPostFlag;
        int years = seniorityYears == null ? 0 : seniorityYears;

        List<SaSalaryRule> all = getAllActiveFromCache();
        List<SaSalaryRule> filtered = new ArrayList<>();
        for (SaSalaryRule r : all) {
            if (r.getStatus() == null || r.getStatus() != 1) {
                continue;
            }
            if (r.getEffectiveDate() != null && date.isBefore(r.getEffectiveDate())) {
                continue;
            }
            if (r.getExpireDate() != null && date.isAfter(r.getExpireDate())) {
                continue;
            }
            int needSpecial = r.getSpecialPostFlag() == null ? 0 : r.getSpecialPostFlag();
            if (needSpecial == 1 && sp != 1) {
                continue;
            }
            int min = r.getSeniorityYearsMin() == null ? 0 : r.getSeniorityYearsMin();
            int max = r.getSeniorityYearsMax() == null ? 100 : r.getSeniorityYearsMax();
            if (years < min || years > max) {
                continue;
            }
            filtered.add(r);
        }
        return filtered;
    }

    @Override
    public void refreshCache() {
        List<SaSalaryRule> active = this.list(new LambdaQueryWrapper<SaSalaryRule>().eq(SaSalaryRule::getStatus, 1));
        stringRedisTemplate.opsForValue().set(CACHE_KEY_ALL_ACTIVE, JSON.toJSONString(active), 10, TimeUnit.MINUTES);
    }

    private List<SaSalaryRule> getAllActiveFromCache() {
        String json = stringRedisTemplate.opsForValue().get(CACHE_KEY_ALL_ACTIVE);
        if (StringUtil.isBlank(json)) {
            refreshCache();
            json = stringRedisTemplate.opsForValue().get(CACHE_KEY_ALL_ACTIVE);
        }
        if (StringUtil.isBlank(json)) {
            return new ArrayList<>();
        }
        return JSON.parseArray(json, SaSalaryRule.class);
    }
}

