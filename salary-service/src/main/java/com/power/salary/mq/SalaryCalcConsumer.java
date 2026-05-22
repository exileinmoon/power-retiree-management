package com.power.salary.mq;

import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.power.common.api.R;
import com.power.salary.client.ArchiveClient;
import com.power.salary.dto.SalaryBaseDTO;
import com.power.salary.entity.SaSalaryCalcRecord;
import com.power.salary.entity.SaSalaryRule;
import com.power.salary.mapper.SaSalaryCalcRecordMapper;
import com.power.salary.service.SaSalaryRuleService;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * 待遇核算消费者：异步计算并落库。
 */
@Component
public class SalaryCalcConsumer {

    private final ArchiveClient archiveClient;
    private final SaSalaryRuleService ruleService;
    private final SaSalaryCalcRecordMapper recordMapper;

    public SalaryCalcConsumer(ArchiveClient archiveClient, SaSalaryRuleService ruleService, SaSalaryCalcRecordMapper recordMapper) {
        this.archiveClient = archiveClient;
        this.ruleService = ruleService;
        this.recordMapper = recordMapper;
    }

    @RabbitListener(queues = "salary.calc.queue")
    public void onMessage(SalaryCalcMessage msg) {
        if (msg == null || msg.getRecordId() == null) {
            return;
        }
        try {
            R<SalaryBaseDTO> baseResp = archiveClient.salaryBase(msg.getRetireeId());
            SalaryBaseDTO base = baseResp == null ? null : baseResp.getData();
            int specialFlag = base == null || base.getSpecialPostFlag() == null ? 0 : base.getSpecialPostFlag();
            int years = base == null || base.getSeniorityYears() == null ? 0 : base.getSeniorityYears();

            List<SaSalaryRule> rules = ruleService.listActive(LocalDate.now(), specialFlag, years);
            SaSalaryRule selected = rules.stream()
                    .max(Comparator.comparing(SaSalaryRule::getEffectiveDate, Comparator.nullsLast(Comparator.naturalOrder())))
                    .orElse(null);

            BigDecimal baseAmount = selected == null || selected.getBaseAmount() == null ? BigDecimal.ZERO : selected.getBaseAmount();
            BigDecimal coefficient = BigDecimal.ONE;
            if (specialFlag == 1 && selected != null && selected.getSpecialCoefficient() != null) {
                coefficient = selected.getSpecialCoefficient();
            }
            BigDecimal total = baseAmount.multiply(coefficient).setScale(2, RoundingMode.HALF_UP);
            BigDecimal specialAmount = total.subtract(baseAmount).max(BigDecimal.ZERO).setScale(2, RoundingMode.HALF_UP);

            Map<String, Object> detail = new HashMap<>();
            detail.put("ruleCode", selected == null ? null : selected.getRuleCode());
            detail.put("ruleName", selected == null ? null : selected.getRuleName());
            detail.put("specialPostFlag", specialFlag);
            detail.put("seniorityYears", years);
            detail.put("baseAmount", baseAmount);
            detail.put("coefficient", coefficient);
            detail.put("specialAmount", specialAmount);
            detail.put("totalAmount", total);

            recordMapper.update(null, new LambdaUpdateWrapper<SaSalaryCalcRecord>()
                    .eq(SaSalaryCalcRecord::getId, msg.getRecordId())
                    .set(SaSalaryCalcRecord::getBaseAmount, baseAmount.setScale(2, RoundingMode.HALF_UP))
                    .set(SaSalaryCalcRecord::getSpecialAmount, specialAmount)
                    .set(SaSalaryCalcRecord::getTotalAmount, total)
                    .set(SaSalaryCalcRecord::getCalcDetail, JSON.toJSONString(detail))
                    .set(SaSalaryCalcRecord::getStatus, 0)
                    .set(SaSalaryCalcRecord::getUpdateTime, LocalDateTime.now()));
        } catch (Exception e) {
            recordMapper.update(null, new LambdaUpdateWrapper<SaSalaryCalcRecord>()
                    .eq(SaSalaryCalcRecord::getId, msg.getRecordId())
                    .set(SaSalaryCalcRecord::getStatus, 8)
                    .set(SaSalaryCalcRecord::getCalcDetail, JSON.toJSONString(errorDetail(e)))
                    .set(SaSalaryCalcRecord::getUpdateTime, LocalDateTime.now()));
        }
    }

    private Map<String, Object> errorDetail(Exception e) {
        Map<String, Object> detail = new HashMap<>();
        detail.put("error", "核算失败");
        detail.put("message", e == null ? null : e.getMessage());
        return detail;
    }
}

