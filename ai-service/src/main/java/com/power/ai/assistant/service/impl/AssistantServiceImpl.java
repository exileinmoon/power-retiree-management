package com.power.ai.assistant.service.impl;

import com.alibaba.fastjson.JSON;
import com.power.ai.assistant.entity.ArRetireeLite;
import com.power.ai.assistant.service.AssistantService;
import com.power.ai.assistant.service.LlmService;
import com.power.ai.assistant.service.RetireeQueryService;
import com.power.ai.entity.AiQaLog;
import com.power.ai.mapper.AiQaLogMapper;
import com.power.common.util.IdUtil;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class AssistantServiceImpl implements AssistantService {

    private final RetireeQueryService retireeQueryService;
    private final LlmService llmService;
    private final AiQaLogMapper qaLogMapper;

    public AssistantServiceImpl(RetireeQueryService retireeQueryService, LlmService llmService, AiQaLogMapper qaLogMapper) {
        this.retireeQueryService = retireeQueryService;
        this.llmService = llmService;
        this.qaLogMapper = qaLogMapper;
    }

    @Override
    public String handle(Long userId, String message) {
        String msg = message == null ? "" : message.trim();
        boolean isArchiveQuery = isArchiveQuery(msg);
        String answer;
        String hitDocCode = null;
        Double confidence = null;

        if (isArchiveQuery) {
            List<ArRetireeLite> list = retireeQueryService.queryByMessage(msg, 5);
            answer = formatRetireeAnswer(list);
            confidence = 0.9;
        } else {
            answer = llmService.chat(msg);
            confidence = 0.6;
        }

        AiQaLog log = new AiQaLog();
        log.setId(IdUtil.nextId());
        log.setUserId(userId);
        log.setQuestion(msg);
        log.setAnswer(answer);
        log.setHitDocCode(hitDocCode);
        log.setConfidence(confidence);
        log.setCreateTime(LocalDateTime.now());
        qaLogMapper.insert(log);

        return answer;
    }

    private boolean isArchiveQuery(String msg) {
        if (msg == null) {
            return false;
        }
        String s = msg.toLowerCase();
        if (s.contains("档案") || s.contains("职工") || s.contains("人员") || s.contains("身份证") || s.contains("工号") || s.contains("编号")) {
            return true;
        }
        return s.matches(".*\\d{17}[\\dx].*");
    }

    private String formatRetireeAnswer(List<ArRetireeLite> list) {
        if (list == null || list.isEmpty()) {
            return "未查询到匹配的离退休职工档案，请提供更明确的姓名/职工编号/身份证号。";
        }
        Map<String, Object> out = new HashMap<>();
        out.put("count", list.size());
        out.put("records", list);
        return "查询到 " + list.size() + " 条离退休职工档案：\n" + JSON.toJSONString(out);
    }
}

