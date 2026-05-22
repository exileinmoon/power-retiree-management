package com.power.archive.controller;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.power.archive.entity.ArRetiree;
import com.power.archive.entity.ArRetireeResume;
import com.power.archive.mapper.ArRetireeMapper;
import com.power.archive.mapper.ArRetireeResumeMapper;
import com.power.archive.vo.SalaryBaseResponse;
import com.power.common.api.R;
import com.power.common.exception.BusinessException;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

/**
 * 内部接口：供其他微服务调用（不走前端页面）。
 */
@RestController
@RequestMapping("/internal/retirees")
public class InternalRetireeController {

    private final ArRetireeMapper arRetireeMapper;
    private final ArRetireeResumeMapper arRetireeResumeMapper;

    public InternalRetireeController(ArRetireeMapper arRetireeMapper, ArRetireeResumeMapper arRetireeResumeMapper) {
        this.arRetireeMapper = arRetireeMapper;
        this.arRetireeResumeMapper = arRetireeResumeMapper;
    }

    @GetMapping("/{id}/salary-base")
    public R<SalaryBaseResponse> salaryBase(@PathVariable Long id) {
        ArRetiree retiree = arRetireeMapper.selectById(id);
        if (retiree == null) {
            throw new BusinessException("离退休职工不存在");
        }
        List<ArRetireeResume> resumes = arRetireeResumeMapper.selectList(new LambdaQueryWrapper<ArRetireeResume>()
                .eq(ArRetireeResume::getRetireeId, id)
                .eq(ArRetireeResume::getRecognizeStatus, 1)
                .eq(ArRetireeResume::getDeleted, 0));

        long totalDays = 0;
        for (ArRetireeResume r : resumes) {
            LocalDate start = r.getStartDate();
            LocalDate end = r.getEndDate() == null ? LocalDate.now() : r.getEndDate();
            if (start == null) {
                continue;
            }
            if (end.isBefore(start)) {
                continue;
            }
            totalDays += ChronoUnit.DAYS.between(start, end) + 1;
        }
        int years = (int) (totalDays / 365);

        SalaryBaseResponse resp = new SalaryBaseResponse();
        resp.setRetireeId(id);
        resp.setSpecialPostFlag(retiree.getSpecialPostFlag() == null ? 0 : retiree.getSpecialPostFlag());
        resp.setSeniorityYears(years);
        return R.ok(resp);
    }
}

