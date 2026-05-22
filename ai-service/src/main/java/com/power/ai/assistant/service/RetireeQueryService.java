package com.power.ai.assistant.service;

import com.power.ai.assistant.entity.ArRetireeLite;

import java.util.List;

public interface RetireeQueryService {

    List<ArRetireeLite> queryByMessage(String message, int limit);
}

