package com.power.ai.assistant.service;

public interface LlmRuntimeConfigService {

    String getApiKey();

    String getModel();

    void setApiKey(String apiKey);

    void setModel(String model);
}

