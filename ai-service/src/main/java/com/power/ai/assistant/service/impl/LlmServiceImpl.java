package com.power.ai.assistant.service.impl;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.power.ai.assistant.config.LlmProperties;
import com.power.ai.assistant.service.LlmService;
import com.power.ai.assistant.service.LlmRuntimeConfigService;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

import java.time.Duration;

@Service
public class LlmServiceImpl implements LlmService {

    private static final Logger log = LoggerFactory.getLogger(LlmServiceImpl.class);

    private final LlmProperties properties;
    private final LlmRuntimeConfigService runtimeConfigService;
    private final WebClient webClient;

    public LlmServiceImpl(LlmProperties properties, LlmRuntimeConfigService runtimeConfigService) {
        this.properties = properties;
        this.runtimeConfigService = runtimeConfigService;
        this.webClient = WebClient.builder()
                .baseUrl(properties.getBaseUrl())
                .defaultHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                .build();
    }

    @Override
    public String chat(String userMessage) {
        String apiKey = runtimeConfigService.getApiKey();
        if (apiKey.isEmpty()) {
            log.warn("LLM apiKey missing");
            return "未配置大模型API密钥，无法调用外部大模型。请为 ai-service 设置环境变量 AI_LLM_API_KEY 或 ARK_API_KEY，或在 application.yml 配置 ai.llm.api-key。";
        }

        JSONObject req = new JSONObject();
        String model = runtimeConfigService.getModel();
        req.put("model", model.isEmpty() ? properties.getModel() : model);
        JSONArray messages = new JSONArray();
        JSONObject m1 = new JSONObject();
        m1.put("role", "system");
        m1.put("content", "你是电力公司离退休职工管理系统的智能助手，回答要简洁、可执行、避免编造。");
        messages.add(m1);
        JSONObject m2 = new JSONObject();
        m2.put("role", "user");
        m2.put("content", userMessage);
        messages.add(m2);
        req.put("messages", messages);
        req.put("temperature", 0.2);

        String path = properties.getChatPath() == null ? "" : properties.getChatPath().trim();
        if (path.isEmpty()) {
            path = "/v1/chat/completions";
        }

        Duration timeout = Duration.ofSeconds(Math.max(1, properties.getTimeoutSeconds()));

        String body = webClient.post()
                .uri(path)
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + apiKey)
                .bodyValue(req)
                .retrieve()
                .bodyToMono(String.class)
                .timeout(timeout)
                .onErrorResume(e -> Mono.just(""))
                .block();

        if (body == null || body.trim().isEmpty()) {
            log.warn("LLM call failed or empty response: baseUrl={}, path={}, model={}",
                    properties.getBaseUrl(), path, model.isEmpty() ? properties.getModel() : model);
            return "大模型服务暂时不可用，请稍后再试。";
        }

        try {
            JSONObject obj = JSON.parseObject(body);
            JSONArray choices = obj.getJSONArray("choices");
            if (choices == null || choices.isEmpty()) {
                return "大模型未返回有效内容。";
            }
            JSONObject c0 = choices.getJSONObject(0);
            JSONObject message = c0.getJSONObject("message");
            if (message == null) {
                return "大模型未返回有效内容。";
            }
            String content = message.getString("content");
            if (content == null) {
                return "大模型未返回有效内容。";
            }
            return content.trim();
        } catch (Exception e) {
            log.warn("LLM response parse failed", e);
            return "大模型返回解析失败。";
        }
    }

}
