package com.power.ai.service.impl;

import com.power.ai.entity.AiPolicyDoc;
import com.power.ai.entity.AiQaLog;
import com.power.ai.mapper.AiQaLogMapper;
import com.power.ai.service.AiPolicyService;
import com.power.ai.service.AiQaService;
import com.power.ai.vo.AskResponse;
import com.power.common.util.IdUtil;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 智能问答服务实现（基于政策知识库检索）。
 */
@Service
public class AiQaServiceImpl implements AiQaService {

    private final AiPolicyService policyService;
    private final AiQaLogMapper qaLogMapper;

    public AiQaServiceImpl(AiPolicyService policyService, AiQaLogMapper qaLogMapper) {
        this.policyService = policyService;
        this.qaLogMapper = qaLogMapper;
    }

    @Override
    public AskResponse ask(Long userId, String question) {
        List<AiPolicyDoc> docs = policyService.searchTop(question, 1);
        AiPolicyDoc hit = docs.isEmpty() ? null : docs.get(0);

        String answer;
        String hitDocCode = null;
        Double confidence = null;
        if (hit == null) {
            answer = "未在政策知识库中检索到直接匹配的条款，请尝试换一种描述或提供更具体的关键词。";
            confidence = 0.1;
        } else {
            hitDocCode = hit.getDocCode();
            confidence = 0.6;
            String content = hit.getContent() == null ? "" : hit.getContent().trim();
            String snippet = content.length() > 300 ? content.substring(0, 300) + "..." : content;
            answer = "根据《" + hit.getTitle() + "》：\n" + snippet;
        }

        AiQaLog log = new AiQaLog();
        log.setId(IdUtil.nextId());
        log.setUserId(userId);
        log.setQuestion(question);
        log.setAnswer(answer);
        log.setHitDocCode(hitDocCode);
        log.setConfidence(confidence);
        log.setCreateTime(LocalDateTime.now());
        qaLogMapper.insert(log);

        AskResponse resp = new AskResponse();
        resp.setAnswer(answer);
        resp.setHitDocCode(hitDocCode);
        resp.setConfidence(confidence);
        return resp;
    }
}

