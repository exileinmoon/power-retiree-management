package com.power.ai.assistant.service.impl;

import com.power.ai.assistant.config.LlmProperties;
import com.power.ai.assistant.service.LlmRuntimeConfigService;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

import java.util.concurrent.atomic.AtomicReference;

@Service
public class LlmRuntimeConfigServiceImpl implements LlmRuntimeConfigService {

    private static final String REDIS_KEY_API_KEY = "ai:llm:apiKey";
    private static final String REDIS_KEY_MODEL = "ai:llm:model";

    private final LlmProperties properties;
    private final StringRedisTemplate stringRedisTemplate;

    private final AtomicReference<String> inMemoryApiKey = new AtomicReference<>("");
    private final AtomicReference<String> inMemoryModel = new AtomicReference<>("");

    public LlmRuntimeConfigServiceImpl(LlmProperties properties, StringRedisTemplate stringRedisTemplate) {
        this.properties = properties;
        this.stringRedisTemplate = stringRedisTemplate;
    }

    @Override
    public String getApiKey() {
        String prop = safe(properties.getApiKey());
        if (!prop.isEmpty()) {
            return prop;
        }
        String env = safe(System.getenv("AI_LLM_API_KEY"));
        if (!env.isEmpty()) {
            return env;
        }
        env = safe(System.getenv("ARK_API_KEY"));
        if (!env.isEmpty()) {
            return env;
        }
        String cached = safe(inMemoryApiKey.get());
        if (!cached.isEmpty()) {
            return cached;
        }
        try {
            String redis = safe(stringRedisTemplate.opsForValue().get(REDIS_KEY_API_KEY));
            if (!redis.isEmpty()) {
                inMemoryApiKey.set(redis);
                return redis;
            }
        } catch (Exception ignored) {
        }
        return "";
    }

    @Override
    public String getModel() {
        String prop = safe(properties.getModel());
        if (!prop.isEmpty()) {
            return prop;
        }
        String env = safe(System.getenv("AI_LLM_MODEL"));
        if (!env.isEmpty()) {
            return env;
        }
        String cached = safe(inMemoryModel.get());
        if (!cached.isEmpty()) {
            return cached;
        }
        try {
            String redis = safe(stringRedisTemplate.opsForValue().get(REDIS_KEY_MODEL));
            if (!redis.isEmpty()) {
                inMemoryModel.set(redis);
                return redis;
            }
        } catch (Exception ignored) {
        }
        return "";
    }

    @Override
    public void setApiKey(String apiKey) {
        String v = safe(apiKey);
        if (v.isEmpty()) {
            return;
        }
        inMemoryApiKey.set(v);
        try {
            stringRedisTemplate.opsForValue().set(REDIS_KEY_API_KEY, v);
        } catch (Exception ignored) {
        }
    }

    @Override
    public void setModel(String model) {
        String v = safe(model);
        if (v.isEmpty()) {
            return;
        }
        inMemoryModel.set(v);
        try {
            stringRedisTemplate.opsForValue().set(REDIS_KEY_MODEL, v);
        } catch (Exception ignored) {
        }
    }

    private String safe(String v) {
        return v == null ? "" : v.trim();
    }
}

