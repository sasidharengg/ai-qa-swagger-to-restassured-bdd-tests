package com.practice.skills;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import com.practice.config.AgentConfig;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

/**
 * Generic Gemini API client.
 * Takes any prompt string, returns the generated text.
 * All prompt construction happens in the instructions/ package.
 */
public class GeminiClientSkill {

    private static final String GEMINI_URL =
            "https://generativelanguage.googleapis.com/v1beta/models/%s:generateContent?key=%s";

    private final AgentConfig config;
    private final HttpClient httpClient;
    private final ObjectMapper objectMapper;

    public GeminiClientSkill(AgentConfig config) {
        this.config = config;
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(30))
                .build();
        this.objectMapper = new ObjectMapper();
    }

    /** Calls Gemini with automatic retry on failure. */
    public String generateWithRetry(String prompt) throws Exception {
        Exception lastError = null;
        for (int attempt = 0; attempt <= config.agentMaxRetries; attempt++) {
            try {
                return generate(prompt);
            } catch (Exception e) {
                lastError = e;
                if (attempt < config.agentMaxRetries) {
                    long waitMs = (long) Math.pow(2, attempt) * 1000;
                    if (config.agentVerbose) {
                        System.out.println("  [Gemini] Attempt " + (attempt + 1) + " failed. Retrying in " + waitMs + "ms...");
                    }
                    Thread.sleep(waitMs);
                }
            }
        }
        throw lastError;
    }

    /** Single Gemini call — no retry. */
    public String generate(String prompt) throws Exception {
        String requestJson = buildRequestJson(prompt);
        String url = String.format(GEMINI_URL, config.geminiModel, config.geminiApiKey);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .header("Content-Type", "application/json")
                .timeout(Duration.ofSeconds(120))
                .POST(HttpRequest.BodyPublishers.ofString(requestJson))
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() != 200) {
            throw new RuntimeException("Gemini API error [HTTP " + response.statusCode() + "]: " + response.body());
        }

        return extractAndClean(response.body());
    }

    private String buildRequestJson(String prompt) throws Exception {
        ObjectNode root = objectMapper.createObjectNode();

        ArrayNode contents = root.putArray("contents");
        contents.addObject().putArray("parts").addObject().put("text", prompt);

        ObjectNode genConfig = root.putObject("generationConfig");
        genConfig.put("temperature", 0.2);
        genConfig.put("maxOutputTokens", 8192);

        return objectMapper.writeValueAsString(root);
    }

    private String extractAndClean(String responseBody) throws Exception {
        JsonNode root = objectMapper.readTree(responseBody);
        JsonNode candidates = root.path("candidates");

        if (candidates.isEmpty()) {
            throw new RuntimeException("Gemini returned no candidates. Response: " + responseBody);
        }

        JsonNode textNode = candidates.get(0).path("content").path("parts").get(0).path("text");
        if (textNode.isMissingNode()) {
            throw new RuntimeException("Unexpected Gemini response structure: " + responseBody);
        }

        // Strip markdown code fences Gemini sometimes wraps output in
        String text = textNode.asText();
        text = text.replaceAll("(?m)^```[a-zA-Z]*\\s*$", "").trim();
        return text;
    }
}
