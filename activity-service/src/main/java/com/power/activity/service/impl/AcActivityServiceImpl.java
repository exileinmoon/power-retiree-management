package com.power.activity.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.power.activity.entity.AcActivity;
import com.power.activity.mapper.AcActivityMapper;
import com.power.activity.service.AcActivityService;
import com.power.common.exception.BusinessException;
import com.power.common.util.StringUtil;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 活动服务实现。
 */
@Service
public class AcActivityServiceImpl extends ServiceImpl<AcActivityMapper, AcActivity> implements AcActivityService {

    @Override
    public IPage<AcActivity> pageActivities(long pageNum, long pageSize, String keyword, Integer status) {
        LambdaQueryWrapper<AcActivity> qw = new LambdaQueryWrapper<>();
        if (StringUtil.isNotBlank(keyword)) {
            qw.and(w -> w.like(AcActivity::getTitle, keyword)
                    .or().like(AcActivity::getType, keyword)
                    .or().like(AcActivity::getLocation, keyword));
        }
        if (status != null) {
            qw.eq(AcActivity::getStatus, status);
        }
        qw.orderByDesc(AcActivity::getCreateTime);
        return this.page(new Page<>(pageNum, pageSize), qw);
    }

    @Override
    public void publish(Long activityId) {
        AcActivity activity = this.getById(activityId);
        if (activity == null) {
            throw new BusinessException("活动不存在");
        }
        if (activity.getStatus() != null && activity.getStatus() == 1) {
            return;
        }
        AcActivity upd = new AcActivity();
        upd.setId(activityId);
        upd.setStatus(1);
        upd.setUpdateTime(LocalDateTime.now());
        this.updateById(upd);
    }

    @Override
    public List<AcActivity> listForExport(String keyword, Integer status) {
        LambdaQueryWrapper<AcActivity> qw = new LambdaQueryWrapper<>();
        if (StringUtil.isNotBlank(keyword)) {
            qw.and(w -> w.like(AcActivity::getTitle, keyword)
                    .or().like(AcActivity::getType, keyword)
                    .or().like(AcActivity::getLocation, keyword));
        }
        if (status != null) {
            qw.eq(AcActivity::getStatus, status);
        }
        qw.orderByDesc(AcActivity::getCreateTime);
        return this.list(qw);
    }
}

