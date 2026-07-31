package com.Resume.ResumeAnalyzerApp.ai.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.web.reactive.function.client.WebClient;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.time.Duration;
import java.util.List;
import java.util.Map;

@Slf4j
@Service
@RequiredArgsConstructor
public class AIServiceImpl implements AIService {

    private final WebClient webClient;
    private final ObjectMapper objectMapper;
    private final StringRedisTemplate stringRedisTemplate;

    @Value("${groq.api.key}")
    private String apiKey;

    @Value("${groq.base-url}")
    private String baseUrl;

    @Value("${groq.model}")
    private String model;

    @Value("${app.cache.llm-ttl:24h}")
    private Duration llmTtl;

    @Override
    public String generate(String prompt) throws IOException {
        return generate(deriveTaskFromPrompt(prompt), prompt);
    }

    @Override
    public String generate(String task, String prompt) throws IOException {
        if (prompt == null || prompt.isBlank()) {
            throw new IllegalArgumentException("Prompt cannot be null or blank");
        }

        String effectiveTask = (task != null && !task.isBlank()) ? task.trim() : deriveTaskFromPrompt(prompt);
        String hash = computeSha256(model + ":" + prompt);
        String redisKey = "llm:" + effectiveTask + ":" + hash;

        // 1. Check Redis Cache
        try {
            String cachedResponse = stringRedisTemplate.opsForValue().get(redisKey);
            if (cachedResponse != null && !cachedResponse.isBlank()) {
                log.info("LLM cache HIT: task=[{}] key=[{}]", effectiveTask, redisKey);
                return cachedResponse;
            }
        } catch (Exception e) {
            log.warn("Redis GET failed for LLM key [{}]. Proceeding with direct LLM call. Error: {}", redisKey, e.getMessage());
        }

        log.info("LLM cache MISS: task=[{}] key=[{}]. Invoking Groq LLM API...", effectiveTask, redisKey);

        // 2. Call External LLM API
        Map<String, Object> body = Map.of(
                "model", model,
                "messages", List.of(
                        Map.of(
                                "role", "user",
                                "content", prompt
                        )
                )
        );

        String responseStr = webClient.post()
                .uri(baseUrl)
                .header("Authorization", "Bearer " + apiKey)
                .header("Content-Type", "application/json")
                .bodyValue(body)
                .retrieve()
                .bodyToMono(String.class)
                .block();

        if (responseStr == null || responseStr.isBlank()) {
            throw new IOException("Invalid AI response: empty");
        }

        JsonNode response = objectMapper.readTree(responseStr);

        if (!response.has("choices") || !response.get("choices").isArray() || response.get("choices").isEmpty()) {
            throw new IOException("Invalid AI response: empty or malformed");
        }

        JsonNode contentNode = response.get("choices").get(0).path("message").path("content");
        String finalResponse = contentNode.isTextual() ? contentNode.asText() : contentNode.toString();

        if (finalResponse == null || finalResponse.isBlank()) {
            throw new IOException("Extracted AI response content is empty");
        }

        // 3. Store Successful Response in Redis
        try {
            stringRedisTemplate.opsForValue().set(redisKey, finalResponse, llmTtl);
            log.info("LLM response cached successfully: key=[{}] TTL=[{}]", redisKey, llmTtl);
        } catch (Exception e) {
            log.warn("Redis SET failed for LLM key [{}]. Error: {}", redisKey, e.getMessage());
        }

        return finalResponse;
    }

    private String computeSha256(String input) {
        try {
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hash = digest.digest(input.getBytes(StandardCharsets.UTF_8));
            StringBuilder hexString = new StringBuilder(hash.length * 2);
            for (byte b : hash) {
                hexString.append(String.format("%02x", b));
            }
            return hexString.toString();
        } catch (NoSuchAlgorithmException e) {
            throw new IllegalStateException("SHA-256 algorithm not available", e);
        }
    }

    private String deriveTaskFromPrompt(String prompt) {
        if (prompt == null) return "general";
        String lower = prompt.toLowerCase();
        if (lower.contains("job description") || lower.contains("job title")) {
            return "jd";
        }
        if (lower.contains("project")) {
            return "resume-projects";
        }
        if (lower.contains("skill")) {
            return "resume-skills";
        }
        if (lower.contains("education") || lower.contains("degree")) {
            return "resume-education";
        }
        if (lower.contains("experience")) {
            return "resume-experience";
        }
        if (lower.contains("certification")) {
            return "resume-certifications";
        }
        if (lower.contains("summary")) {
            return "resume-summary";
        }
        return "general";
    }
}