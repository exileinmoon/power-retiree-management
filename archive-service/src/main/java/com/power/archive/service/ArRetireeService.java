package com.power.archive.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.power.archive.entity.ArRetiree;

import java.util.List;

/**
 * 离退休职工档案服务。
 */
public interface ArRetireeService extends IService<ArRetiree> {

    IPage<ArRetiree> pageRetirees(long pageNum, long pageSize, String keyword, Integer archiveStatus);

    void createRetiree(ArRetiree retiree);

    void updateRetiree(ArRetiree retiree);

    void archive(Long retireeId, Long operatorId, String reason);

    List<ArRetiree> listForExport(String keyword, Integer archiveStatus);
}

