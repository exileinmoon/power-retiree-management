package com.power.salary.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.power.common.exception.BusinessException;
import com.power.common.util.IdUtil;
import com.power.salary.constant.SalaryMqConstants;
import com.power.salary.entity.SaSalaryCalcRecord;
import com.power.salary.mapper.SaSalaryCalcRecordMapper;
import com.power.salary.mq.SalaryCalcMessage;
import com.power.salary.service.SaSalaryCalcService;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 待遇核算服务实现（发起异步核算）。
 */
@Service
public class SaSalaryCalcServiceImpl extends ServiceImpl<SaSalaryCalcRecordMapper, SaSalaryCalcRecord> implements SaSalaryCalcService {

    private final RabbitTemplate rabbitTemplate;

    public SaSalaryCalcServiceImpl(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    @Override
    public IPage<SaSalaryCalcRecord> pageRecords(long pageNum, long pageSize, Long retireeId, String periodYyyymm, String periodPrefix) {
        LambdaQueryWrapper<SaSalaryCalcRecord> qw = new LambdaQueryWrapper<>();
        if (retireeId != null) {
            qw.eq(SaSalaryCalcRecord::getRetireeId, retireeId);
        }
        if (periodYyyymm != null && !periodYyyymm.trim().isEmpty()) {
            qw.eq(SaSalaryCalcRecord::getPeriodYyyymm, periodYyyymm.trim());
        } else if (periodPrefix != null && !periodPrefix.trim().isEmpty()) {
            qw.likeRight(SaSalaryCalcRecord::getPeriodYyyymm, periodPrefix.trim());
        }
        qw.orderByDesc(SaSalaryCalcRecord::getCreateTime);
        return this.page(new Page<>(pageNum, pageSize), qw);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public SaSalaryCalcRecord requestCalc(Long retireeId, String periodYyyymm) {
        if (retireeId == null) {
            throw new BusinessException("离退休职工ID不能为空");
        }
        if (periodYyyymm == null || periodYyyymm.trim().isEmpty()) {
            throw new BusinessException("核算期不能为空");
        }

        SaSalaryCalcRecord exists = this.getOne(new LambdaQueryWrapper<SaSalaryCalcRecord>()
                .eq(SaSalaryCalcRecord::getRetireeId, retireeId)
                .eq(SaSalaryCalcRecord::getPeriodYyyymm, periodYyyymm.trim())
                .last("limit 1"));
        if (exists != null) {
            return exists;
        }

        SaSalaryCalcRecord record = new SaSalaryCalcRecord();
        record.setId(IdUtil.nextId());
        record.setRetireeId(retireeId);
        record.setPeriodYyyymm(periodYyyymm.trim());
        record.setBaseAmount(BigDecimal.ZERO);
        record.setSpecialAmount(BigDecimal.ZERO);
        record.setTotalAmount(BigDecimal.ZERO);
        record.setCalcDetail(null);
        record.setStatus(9);
        record.setCreateTime(LocalDateTime.now());
        record.setUpdateTime(LocalDateTime.now());
        this.save(record);

        SalaryCalcMessage msg = new SalaryCalcMessage();
        msg.setRecordId(record.getId());
        msg.setRetireeId(retireeId);
        msg.setPeriodYyyymm(periodYyyymm.trim());
        rabbitTemplate.convertAndSend(SalaryMqConstants.EXCHANGE, SalaryMqConstants.ROUTING_KEY_CALC, msg);
        return record;
    }

    @Override
    public List<SaSalaryCalcRecord> listForExport(Long retireeId, String periodYyyymm, String periodPrefix) {
        LambdaQueryWrapper<SaSalaryCalcRecord> qw = new LambdaQueryWrapper<>();
        if (retireeId != null) {
            qw.eq(SaSalaryCalcRecord::getRetireeId, retireeId);
        }
        if (periodYyyymm != null && !periodYyyymm.trim().isEmpty()) {
            qw.eq(SaSalaryCalcRecord::getPeriodYyyymm, periodYyyymm.trim());
        } else if (periodPrefix != null && !periodPrefix.trim().isEmpty()) {
            qw.likeRight(SaSalaryCalcRecord::getPeriodYyyymm, periodPrefix.trim());
        }
        qw.orderByDesc(SaSalaryCalcRecord::getCreateTime);
        return this.list(qw);
    }
}
