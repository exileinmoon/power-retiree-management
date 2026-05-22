package com.power.ai.assistant.controller;

import com.power.ai.assistant.config.LlmProperties;
import com.power.ai.assistant.dto.ChatRequest;
import com.power.ai.assistant.dto.SetApiKeyRequest;
import com.power.ai.assistant.dto.SetModelRequest;
import com.power.ai.assistant.service.AssistantService;
import com.power.ai.assistant.service.LlmRuntimeConfigService;
import com.power.ai.assistant.vo.ChatResponse;
import com.power.common.api.R;
import com.power.common.constant.SecurityConstants;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/assistant")
@Validated
public class AssistantController {

    private final AssistantService assistantService;
    private final LlmProperties llmProperties;
    private final LlmRuntimeConfigService runtimeConfigService;

    public AssistantController(AssistantService assistantService, LlmProperties llmProperties, LlmRuntimeConfigService runtimeConfigService) {
        this.assistantService = assistantService;
        this.llmProperties = llmProperties;
        this.runtimeConfigService = runtimeConfigService;
    }

    @PostMapping("/chat")
    public R<ChatResponse> chat(@Validated @RequestBody ChatRequest req,
                                @RequestHeader(value = SecurityConstants.HEADER_USER_ID, required = false) String userIdHeader) {
        Long userId = parseLong(userIdHeader);
        String reply = assistantService.handle(userId, req.getMessage());
        ChatResponse resp = new ChatResponse();
        resp.setReply(reply);
        resp.setMode("auto");
        return R.ok(resp);
    }

    @GetMapping("/config")
    public R<Map<String, Object>> config() {
        String propKey = safe(llmProperties.getApiKey());
        String envAi = safe(System.getenv("AI_LLM_API_KEY"));
        String envArk = safe(System.getenv("ARK_API_KEY"));
        String envModel = safe(System.getenv("AI_LLM_MODEL"));

        String effectiveKey = safe(runtimeConfigService.getApiKey());
        String effectiveModel = safe(runtimeConfigService.getModel());

        Map<String, Object> out = new HashMap<>();
        out.put("baseUrl", llmProperties.getBaseUrl());
        out.put("chatPath", llmProperties.getChatPath());
        out.put("model", effectiveModel.isEmpty() ? llmProperties.getModel() : effectiveModel);
        out.put("timeoutSeconds", llmProperties.getTimeoutSeconds());
        out.put("apiKeyPresent", !effectiveKey.isEmpty());
        out.put("apiKeyLength", effectiveKey.isEmpty() ? 0 : effectiveKey.length());
        out.put("apiKeyTail4", tail(effectiveKey, 4));
        out.put("env_AI_LLM_API_KEY_present", !envAi.isEmpty());
        out.put("env_ARK_API_KEY_present", !envArk.isEmpty());
        out.put("env_AI_LLM_MODEL_present", !envModel.isEmpty());
        out.put("prop_ai_llm_api_key_present", !propKey.isEmpty());
        out.put("prop_ai_llm_model_present", !safe(llmProperties.getModel()).isEmpty());
        return R.ok(out);
    }

    @PostMapping("/config/api-key")
    public R<Void> setApiKey(@Validated @RequestBody SetApiKeyRequest req) {
        runtimeConfigService.setApiKey(req.getApiKey());
        return R.ok();
    }

    @PostMapping("/config/model")
    public R<Void> setModel(@Validated @RequestBody SetModelRequest req) {
        runtimeConfigService.setModel(req.getModel());
        return R.ok();
    }

    private Long parseLong(String v) {
        try {
            return v == null ? null : Long.parseLong(v);
        } catch (Exception e) {
            return null;
        }
    }

    private String safe(String v) {
        return v == null ? "" : v.trim();
    }

    private String tail(String v, int n) {
        if (v == null || v.isEmpty()) {
            return "";
        }
        int len = v.length();
        int start = Math.max(0, len - Math.max(1, n));
        return v.substring(start);
    }
}
