package com.power.activity.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.power.activity.entity.AcActivity;

import java.util.List;

/**
 * 活动服务。
 */
public interface AcActivityService extends IService<AcActivity> {

    IPage<AcActivity> pageActivities(long pageNum, long pageSize, String keyword, Integer status);

    void publish(Long activityId);

    List<AcActivity> listForExport(String keyword, Integer status);
}

