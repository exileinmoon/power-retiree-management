package com.power.ai.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.power.ai.entity.AiPolicyDoc;

import java.util.List;

/**
 * 政策知识库服务。
 */
public interface AiPolicyService extends IService<AiPolicyDoc> {

    IPage<AiPolicyDoc> pageDocs(long pageNum, long pageSize, String keyword, String category, Integer status);

    List<AiPolicyDoc> searchTop(String question, int limit);
}

