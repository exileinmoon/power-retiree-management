package com.power.activity.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.power.activity.entity.AcActivitySignup;

import java.util.List;

/**
 * 活动报名服务。
 */
public interface AcActivitySignupService extends IService<AcActivitySignup> {

    AcActivitySignup signup(Long activityId, Long retireeId);

    AcActivitySignup checkin(Long activityId, Long retireeId);

    AcActivitySignup cancel(Long activityId, Long retireeId);

    AcActivitySignup updateSignup(Long activityId, Long signupId, Integer status, String remark);

    IPage<AcActivitySignup> pageSignups(long pageNum, long pageSize, Long activityId, Integer status, Long retireeId);

    List<AcActivitySignup> listForExport(Long activityId, Integer status);
}
