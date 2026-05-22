package com.power.ai.service;

import com.power.ai.vo.AskResponse;

/**
 * 智能问答服务。
 */
public interface AiQaService {

    AskResponse ask(Long userId, String question);
}

