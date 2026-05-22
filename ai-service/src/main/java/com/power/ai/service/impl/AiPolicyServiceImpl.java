package com.power.ai.service.impl;

import com.alibaba.fastjson.JSON;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.power.ai.entity.AiPolicyDoc;
import com.power.ai.mapper.AiPolicyDocMapper;
import com.power.ai.service.AiPolicyService;
import com.power.common.util.StringUtil;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.TimeUnit;

/**
 * 政策知识库服务实现（含简单检索缓存）。
 */
@Service
public class AiPolicyServiceImpl extends ServiceImpl<AiPolicyDocMapper, AiPolicyDoc> implements AiPolicyService {

    private final StringRedisTemplate stringRedisTemplate;

    public AiPolicyServiceImpl(StringRedisTemplate stringRedisTemplate) {
        this.stringRedisTemplate = stringRedisTemplate;
    }

    @Override
    public IPage<AiPolicyDoc> pageDocs(long pageNum, long pageSize, String keyword, String category, Integer status) {
        LambdaQueryWrapper<AiPolicyDoc> qw = new LambdaQueryWrapper<>();
        if (StringUtil.isNotBlank(keyword)) {
            qw.and(w -> w.like(AiPolicyDoc::getTitle, keyword).or().like(AiPolicyDoc::getContent, keyword).or().like(AiPolicyDoc::getDocCode, keyword));
        }
        if (StringUtil.isNotBlank(category)) {
            qw.eq(AiPolicyDoc::getCategory, category.trim());
        }
        if (status != null) {
            qw.eq(AiPolicyDoc::getStatus, status);
        }
        qw.orderByDesc(AiPolicyDoc::getPublishDate).orderByDesc(AiPolicyDoc::getCreateTime);
        return this.page(new Page<>(pageNum, pageSize), qw);
    }

    @Override
    public List<AiPolicyDoc> searchTop(String question, int limit) {
        String q = question == null ? "" : question.trim();
        if (q.isEmpty()) {
            return this.list(new LambdaQueryWrapper<AiPolicyDoc>().eq(AiPolicyDoc::getStatus, 1).last("limit " + Math.max(1, limit)));
        }
        String cacheKey = "ai:policy:search:" + Integer.toHexString(q.hashCode());
        String cachedJson = stringRedisTemplate.opsForValue().get(cacheKey);
        if (StringUtil.isNotBlank(cachedJson)) {
            List<AiPolicyDoc> cached = JSON.parseArray(cachedJson, AiPolicyDoc.class);
            return cached == null ? new ArrayList<>() : cached;
        }

        List<AiPolicyDoc> list = this.list(new LambdaQueryWrapper<AiPolicyDoc>()
                .eq(AiPolicyDoc::getStatus, 1)
                .and(w -> w.like(AiPolicyDoc::getTitle, q).or().like(AiPolicyDoc::getContent, q))
                .orderByDesc(AiPolicyDoc::getPublishDate)
                .last("limit " + Math.max(1, limit)));

        if (!list.isEmpty()) {
            stringRedisTemplate.opsForValue().set(cacheKey, JSON.toJSONString(list), 10, TimeUnit.MINUTES);
        }
        return list;
    }
}
