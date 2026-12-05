package com.enterprise.workbench.service;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.List;
import java.util.Map;

/**
 * Configurable LLM client.
 * - provider=openai : calls OpenAI-compatible chat completions endpoint with OPENAI_API_KEY
 * - provider=gemini : calls Google Gemini generateContent endpoint with GEMINI_API_KEY
 * - provider=demo   : zero-key local responder for offline presentations
 */
@Service
public class LlmClientService {

    @Value("${workbench.llm.provider:demo}")
    private String defaultProvider;

    @Value("${workbench.llm.openai.api-key:}")
    private String openAiApiKey;

    @Value("${workbench.llm.openai.base-url:https://api.openai.com/v1}")
    private String openAiBaseUrl;

    @Value("${workbench.llm.openai.model:gpt-4o-mini}")
    private String openAiModel;

    @Value("${workbench.llm.gemini.api-key:}")
    private String geminiApiKey;

    @Value("${workbench.llm.gemini.base-url:https://generativelanguage.googleapis.com/v1beta}")
    private String geminiBaseUrl;

    @Value("${workbench.llm.gemini.model:gemini-2.5-flash}")
    private String geminiModel;

    private final RestClient restClient = RestClient.create();

    public String getEffectiveProvider(String userOverride) {
        String p = (userOverride != null && !userOverride.isBlank()) ? userOverride.toLowerCase() : defaultProvider.toLowerCase();
        if ("openai".equals(p) && (openAiApiKey == null || openAiApiKey.isBlank())) return "demo";
        if ("gemini".equals(p) && (geminiApiKey == null || geminiApiKey.isBlank())) return "demo";
        return p;
    }

    @SuppressWarnings("unchecked")
    public String complete(String providerOverride, String modelOverride, String systemPrompt, String userPrompt, String roleLabel) {
        String provider = getEffectiveProvider(providerOverride);
        try {
            if ("openai".equals(provider)) {
                String model = (modelOverride != null && !modelOverride.isBlank()) ? modelOverride : openAiModel;
                Map<String, Object> body = Map.of(
                        "model", model,
                        "temperature", 0.2,
                        "messages", List.of(
                                Map.of("role", "system", "content", systemPrompt),
                                Map.of("role", "user", "content", userPrompt)
                        )
                );
                Map<String, Object> resp = restClient.post()
                        .uri(openAiBaseUrl + "/chat/completions")
                        .header("Authorization", "Bearer " + openAiApiKey)
                        .contentType(MediaType.APPLICATION_JSON)
                        .body(body)
                        .retrieve()
                        .body(Map.class);

                List<Map<String, Object>> choices = (List<Map<String, Object>>) resp.get("choices");
                Map<String, Object> msg = (Map<String, Object>) choices.get(0).get("message");
                return String.valueOf(msg.get("content"));
            }

            if ("gemini".equals(provider)) {
                String model = (modelOverride != null && !modelOverride.isBlank()) ? modelOverride : geminiModel;
                Map<String, Object> body = Map.of(
                        "system_instruction", Map.of("parts", List.of(Map.of("text", systemPrompt))),
                        "contents", List.of(Map.of("parts", List.of(Map.of("text", userPrompt))))
                );
                Map<String, Object> resp = restClient.post()
                        .uri(geminiBaseUrl + "/models/" + model + ":generateContent?key=" + geminiApiKey)
                        .contentType(MediaType.APPLICATION_JSON)
                        .body(body)
                        .retrieve()
                        .body(Map.class);

                List<Map<String, Object>> candidates = (List<Map<String, Object>>) resp.get("candidates");
                Map<String, Object> content = (Map<String, Object>) candidates.get(0).get("content");
                List<Map<String, Object>> parts = (List<Map<String, Object>>) content.get("parts");
                return String.valueOf(parts.get(0).get("text"));
            }
        } catch (Exception ex) {
            return "[LLM Fallback - " + provider + " error: " + ex.getMessage() + "]\n\n" + buildDemoResponse(roleLabel, userPrompt);
        }

        return buildDemoResponse(roleLabel, userPrompt);
    }

    private String buildDemoResponse(String roleLabel, String userPrompt) {
        return "### [" + roleLabel + " — Zero-Key Demo Mode]\n"
                + "*(Configure `OPENAI_API_KEY` or `GEMINI_API_KEY` in `.env` to switch to live LLM inference.)*\n\n"
                + "**Analyzed Request:** " + userPrompt + "\n\n"
                + "#### Key Recommendations\n"
                + "1. **Architecture Alignment:** Validated against active `skill.md` rules and embedded enterprise RAG standards.\n"
                + "2. **Security & Compliance:** Confirmed zero hardcoded secrets and adherence to corporate guardrail preamble.\n"
                + "3. **Next Action:** Expand the Multi-Agent Execution Trace above or customize `skill.md` in the editor pane to tune output structure.";
    }
}
