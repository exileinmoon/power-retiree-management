package com.power.archive.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.power.archive.entity.ArArchiveRecord;
import com.power.archive.entity.ArRetiree;
import com.power.archive.mapper.ArArchiveRecordMapper;
import com.power.archive.mapper.ArRetireeMapper;
import com.power.archive.service.ArRetireeService;
import com.power.common.exception.BusinessException;
import com.power.common.util.IdUtil;
import com.power.common.util.StringUtil;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 离退休职工档案服务实现。
 */
@Service
public class ArRetireeServiceImpl extends ServiceImpl<ArRetireeMapper, ArRetiree> implements ArRetireeService {

    private final ArArchiveRecordMapper arArchiveRecordMapper;

    public ArRetireeServiceImpl(ArArchiveRecordMapper arArchiveRecordMapper) {
        this.arArchiveRecordMapper = arArchiveRecordMapper;
    }

    @Override
    public IPage<ArRetiree> pageRetirees(long pageNum, long pageSize, String keyword, Integer archiveStatus) {
        LambdaQueryWrapper<ArRetiree> qw = new LambdaQueryWrapper<>();
        if (StringUtil.isNotBlank(keyword)) {
            qw.and(w -> w.like(ArRetiree::getName, keyword)
                    .or().like(ArRetiree::getEmpNo, keyword)
                    .or().like(ArRetiree::getIdCard, keyword));
        }
        if (archiveStatus != null) {
            qw.eq(ArRetiree::getArchiveStatus, archiveStatus);
        }
        qw.orderByDesc(ArRetiree::getCreateTime);
        return this.page(new Page<>(pageNum, pageSize), qw);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void createRetiree(ArRetiree retiree) {
        if (retiree == null) {
            throw new BusinessException("档案信息不能为空");
        }
        if (StringUtil.isBlank(retiree.getEmpNo())) {
            throw new BusinessException("职工编号不能为空");
        }
        if (StringUtil.isBlank(retiree.getName())) {
            throw new BusinessException("姓名不能为空");
        }
        if (StringUtil.isBlank(retiree.getIdCard())) {
            throw new BusinessException("身份证号不能为空");
        }

        boolean empNoExists = this.count(new LambdaQueryWrapper<ArRetiree>().eq(ArRetiree::getEmpNo, retiree.getEmpNo())) > 0;
        if (empNoExists) {
            throw new BusinessException("职工编号已存在");
        }
        boolean idCardExists = this.count(new LambdaQueryWrapper<ArRetiree>().eq(ArRetiree::getIdCard, retiree.getIdCard())) > 0;
        if (idCardExists) {
            throw new BusinessException("身份证号已存在");
        }

        if (retiree.getId() == null) {
            retiree.setId(IdUtil.nextId());
        }
        if (retiree.getGender() == null) {
            retiree.setGender(0);
        }
        if (retiree.getArchiveStatus() == null) {
            retiree.setArchiveStatus(0);
        }
        if (retiree.getSpecialPostFlag() == null) {
            retiree.setSpecialPostFlag(0);
        }
        retiree.setDeleted(0);
        this.save(retiree);
    }

    @Override
    public void updateRetiree(ArRetiree retiree) {
        if (retiree == null || retiree.getId() == null) {
            throw new BusinessException("档案ID不能为空");
        }
        this.updateById(retiree);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void archive(Long retireeId, Long operatorId, String reason) {
        ArRetiree retiree = this.getById(retireeId);
        if (retiree == null) {
            throw new BusinessException("档案不存在");
        }
        if (retiree.getArchiveStatus() != null && retiree.getArchiveStatus() == 1) {
            throw new BusinessException("该档案已归档");
        }

        ArRetiree upd = new ArRetiree();
        upd.setId(retireeId);
        upd.setArchiveStatus(1);
        this.updateById(upd);

        ArArchiveRecord record = new ArArchiveRecord();
        record.setId(IdUtil.nextId());
        record.setRetireeId(retireeId);
        record.setOperatorId(operatorId);
        record.setAction("ARCHIVE");
        record.setReason(reason);
        record.setActionTime(LocalDateTime.now());
        arArchiveRecordMapper.insert(record);
    }

    @Override
    public List<ArRetiree> listForExport(String keyword, Integer archiveStatus) {
        LambdaQueryWrapper<ArRetiree> qw = new LambdaQueryWrapper<>();
        if (StringUtil.isNotBlank(keyword)) {
            qw.and(w -> w.like(ArRetiree::getName, keyword)
                    .or().like(ArRetiree::getEmpNo, keyword)
                    .or().like(ArRetiree::getIdCard, keyword));
        }
        if (archiveStatus != null) {
            qw.eq(ArRetiree::getArchiveStatus, archiveStatus);
        }
        qw.orderByDesc(ArRetiree::getCreateTime);
        return this.list(qw);
    }
}

