package com.power.salary.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.power.salary.entity.SaSalaryCalcRecord;

import java.util.List;

/**
 * 待遇核算服务。
 */
public interface SaSalaryCalcService extends IService<SaSalaryCalcRecord> {

    IPage<SaSalaryCalcRecord> pageRecords(long pageNum, long pageSize, Long retireeId, String periodYyyymm, String periodPrefix);

    SaSalaryCalcRecord requestCalc(Long retireeId, String periodYyyymm);

    List<SaSalaryCalcRecord> listForExport(Long retireeId, String periodYyyymm, String periodPrefix);
}
