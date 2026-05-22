package com.power.activity.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.power.activity.client.ArchiveClient;
import com.power.activity.entity.AcActivity;
import com.power.activity.entity.AcActivitySignup;
import com.power.activity.mapper.AcActivityMapper;
import com.power.activity.mapper.AcActivitySignupMapper;
import com.power.activity.service.AcActivitySignupService;
import com.power.common.api.R;
import com.power.common.exception.BusinessException;
import com.power.common.util.IdUtil;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 活动报名服务实现。
 */
@Service
public class AcActivitySignupServiceImpl extends ServiceImpl<AcActivitySignupMapper, AcActivitySignup> implements AcActivitySignupService {

    private final AcActivityMapper activityMapper;
    private final ArchiveClient archiveClient;

    public AcActivitySignupServiceImpl(AcActivityMapper activityMapper, ArchiveClient archiveClient) {
        this.activityMapper = activityMapper;
        this.archiveClient = archiveClient;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public AcActivitySignup signup(Long activityId, Long retireeId) {
        if (activityId == null || retireeId == null) {
            throw new BusinessException("参数不能为空");
        }
        AcActivity activity = activityMapper.selectById(activityId);
        if (activity == null) {
            throw new BusinessException("活动不存在");
        }
        if (activity.getStatus() == null || activity.getStatus() != 1) {
            throw new BusinessException("活动未发布，不能报名");
        }

        R<?> retireeResp = archiveClient.retireeDetail(retireeId);
        if (retireeResp == null || retireeResp.getCode() != 200 || retireeResp.getData() == null) {
            throw new BusinessException("离退休职工不存在");
        }

        AcActivitySignup exists = this.getOne(new LambdaQueryWrapper<AcActivitySignup>()
                .eq(AcActivitySignup::getActivityId, activityId)
                .eq(AcActivitySignup::getRetireeId, retireeId)
                .last("limit 1"));
        if (exists != null) {
            return exists;
        }

        int cap = activity.getCapacity() == null ? 0 : activity.getCapacity();
        if (cap > 0) {
            Long cnt = this.count(new LambdaQueryWrapper<AcActivitySignup>()
                    .eq(AcActivitySignup::getActivityId, activityId)
                    .in(AcActivitySignup::getStatus, 0, 1));
            if (cnt != null && cnt >= cap) {
                throw new BusinessException("活动人数已满");
            }
        }

        AcActivitySignup signup = new AcActivitySignup();
        signup.setId(IdUtil.nextId());
        signup.setActivityId(activityId);
        signup.setRetireeId(retireeId);
        signup.setStatus(0);
        signup.setCreateTime(LocalDateTime.now());
        this.save(signup);
        return signup;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public AcActivitySignup checkin(Long activityId, Long retireeId) {
        AcActivitySignup signup = this.getOne(new LambdaQueryWrapper<AcActivitySignup>()
                .eq(AcActivitySignup::getActivityId, activityId)
                .eq(AcActivitySignup::getRetireeId, retireeId)
                .last("limit 1"));
        if (signup == null) {
            throw new BusinessException("未报名，不能签到");
        }
        if (signup.getStatus() != null && signup.getStatus() == 1) {
            return signup;
        }
        AcActivitySignup upd = new AcActivitySignup();
        upd.setId(signup.getId());
        upd.setStatus(1);
        this.updateById(upd);
        return this.getById(signup.getId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public AcActivitySignup cancel(Long activityId, Long retireeId) {
        AcActivitySignup signup = this.getOne(new LambdaQueryWrapper<AcActivitySignup>()
                .eq(AcActivitySignup::getActivityId, activityId)
                .eq(AcActivitySignup::getRetireeId, retireeId)
                .last("limit 1"));
        if (signup == null) {
            throw new BusinessException("未报名，不能取消");
        }
        if (signup.getStatus() != null && signup.getStatus() == 2) {
            return signup;
        }
        AcActivitySignup upd = new AcActivitySignup();
        upd.setId(signup.getId());
        upd.setStatus(2);
        this.updateById(upd);
        return this.getById(signup.getId());
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public AcActivitySignup updateSignup(Long activityId, Long signupId, Integer status, String remark) {
        AcActivitySignup exists = this.getById(signupId);
        if (exists == null || (activityId != null && !activityId.equals(exists.getActivityId()))) {
            throw new BusinessException("报名记录不存在");
        }
        if (status != null) {
            if (status != 0 && status != 1 && status != 2) {
                throw new BusinessException("状态值不合法");
            }
        }
        AcActivitySignup upd = new AcActivitySignup();
        upd.setId(signupId);
        upd.setStatus(status);
        upd.setRemark(remark);
        this.updateById(upd);
        return this.getById(signupId);
    }

    @Override
    public IPage<AcActivitySignup> pageSignups(long pageNum, long pageSize, Long activityId, Integer status, Long retireeId) {
        LambdaQueryWrapper<AcActivitySignup> qw = new LambdaQueryWrapper<>();
        if (activityId != null) {
            qw.eq(AcActivitySignup::getActivityId, activityId);
        }
        if (status != null) {
            qw.eq(AcActivitySignup::getStatus, status);
        }
        if (retireeId != null) {
            qw.eq(AcActivitySignup::getRetireeId, retireeId);
        }
        qw.orderByDesc(AcActivitySignup::getCreateTime);
        return this.page(new Page<>(pageNum, pageSize), qw);
    }

    @Override
    public List<AcActivitySignup> listForExport(Long activityId, Integer status) {
        LambdaQueryWrapper<AcActivitySignup> qw = new LambdaQueryWrapper<>();
        if (activityId != null) {
            qw.eq(AcActivitySignup::getActivityId, activityId);
        }
        if (status != null) {
            qw.eq(AcActivitySignup::getStatus, status);
        }
        qw.orderByDesc(AcActivitySignup::getCreateTime);
        return this.list(qw);
    }
}
