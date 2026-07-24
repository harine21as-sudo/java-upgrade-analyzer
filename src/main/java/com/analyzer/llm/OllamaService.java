package com.analyzer.llm;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.springframework.http.*;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import org.springframework.http.client.SimpleClientHttpRequestFactory;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import com.analyzer.ai.RuleMetadata;
import com.analyzer.ai.RuleRepository;

@Service
public class OllamaService {

    private final RestTemplate restTemplate;
    private final ObjectMapper objectMapper = new ObjectMapper();

    private static final String OLLAMA_URL = "http://localhost:11434/api/generate";

    // Better cache key
    private final Map<String, String> explanationCache = new ConcurrentHashMap<>();

    public OllamaService() {
        SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
        factory.setConnectTimeout(5000);
        factory.setReadTimeout(120000); // 120 seconds - generous, avoids false timeouts on slower CPU-only inference
        this.restTemplate = new RestTemplate(factory);
    }

    public String explain(String ruleId, String severity, String ruleMessage, String codeSnippet) {

        String cacheKey = ruleId;

        return explanationCache.computeIfAbsent(cacheKey,
                key -> callModel(ruleId, severity, ruleMessage, codeSnippet));
    }

    private String callModel(String ruleId, String severity, String ruleMessage, String codeSnippet) {

        RuleMetadata metadata = RuleRepository.get(ruleId);

        String prompt = String.format("""
You are a senior Java migration engineer.

Rewrite the following structured data into a clear explanation.

Migration Target:
Java 8 -> Java 11

Rule ID:
%s

Severity:
%s

Issue:
%s

Why:
%s

Impact:
%s

Recommended Migration:
%s

Detected Code:
%s

Instructions:
- Explain in plain English
- Max 120 words
- Cover:
  1. What the issue is
  2. Why it matters for Java 11
  3. How to fix it
- Base your explanation ONLY on the provided fields
- Do NOT add external assumptions
- Return plain text only
""",
                ruleId,
                severity,
                ruleMessage,
                metadata.getWhy(),
                metadata.getImpact(),
                metadata.getRecommendation(),
                codeSnippet
        );

        try {
            String requestBody = objectMapper.writeValueAsString(
                    new OllamaRequest(
                            "phi3:mini",// 🔥 better model
                            prompt,
                            false,
                            new OllamaOptions(100),
                            -1
                    )
            );

            HttpHeaders headers = new HttpHeaders();
            headers.setContentType(MediaType.APPLICATION_JSON);

            HttpEntity<String> request = new HttpEntity<>(requestBody, headers);

            ResponseEntity<String> response =
                    restTemplate.postForEntity(OLLAMA_URL, request, String.class);

            JsonNode json = objectMapper.readTree(response.getBody());

            return json.get("response").asText().trim();

        } catch (Exception e) {
            e.printStackTrace();
            return fallbackExplanation(ruleMessage, metadata);
        }
    }

    private String fallbackExplanation(String ruleMessage, RuleMetadata metadata) {
        return String.format(
                "%s. This issue affects Java 11 migration. Recommended fix: %s",
                ruleMessage,
                metadata.getRecommendation()
        );
    }

    // ---------------- REQUEST CLASSES ----------------

    private static class OllamaRequest {
        public String model;
        public String prompt;
        public boolean stream;
        public OllamaOptions options;
        public int keep_alive;

        public OllamaRequest(String model, String prompt, boolean stream,
                             OllamaOptions options, int keep_alive) {
            this.model = model;
            this.prompt = prompt;
            this.stream = stream;
            this.options = options;
            this.keep_alive = keep_alive;
        }
    }

    private static class OllamaOptions {
        public int num_predict;

        public OllamaOptions(int num_predict) {
            this.num_predict = num_predict;
        }
    }
}