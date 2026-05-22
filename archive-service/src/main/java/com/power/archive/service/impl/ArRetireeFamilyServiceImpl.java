package com.power.archive.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.power.archive.entity.ArRetireeFamily;
import com.power.archive.mapper.ArRetireeFamilyMapper;
import com.power.archive.service.ArRetireeFamilyService;
import com.power.common.exception.BusinessException;
import com.power.common.util.IdUtil;
import org.springframework.stereotype.Service;

import java.util.List;

/**
 * 家属信息服务实现。
 */
@Service
public class ArRetireeFamilyServiceImpl extends ServiceImpl<ArRetireeFamilyMapper, ArRetireeFamily> implements ArRetireeFamilyService {

    @Override
    public List<ArRetireeFamily> listByRetireeId(Long retireeId) {
        return this.list(new LambdaQueryWrapper<ArRetireeFamily>()
                .eq(ArRetireeFamily::getRetireeId, retireeId)
                .orderByDesc(ArRetireeFamily::getCreateTime));
    }

    @Override
    public void addFamily(ArRetireeFamily family) {
        if (family == null || family.getRetireeId() == null) {
            throw new BusinessException("离退休职工ID不能为空");
        }
        if (family.getId() == null) {
            family.setId(IdUtil.nextId());
        }
        if (family.getDeleted() == null) {
            family.setDeleted(0);
        }
        if (family.getIsDependant() == null) {
            family.setIsDependant(0);
        }
        this.save(family);
    }

    @Override
    public void updateFamily(ArRetireeFamily family) {
        if (family == null || family.getId() == null) {
            throw new BusinessException("家属ID不能为空");
        }
        this.updateById(family);
    }

    @Override
    public void deleteFamily(Long familyId) {
        if (familyId == null) {
            return;
        }
        this.removeById(familyId);
    }
}

