package com.practice.agent;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;

/**
 * Calls the Gemini REST API to generate REST Assured test cases from an OpenAPI spec.
 * Uses Java's built-in HttpClient (Java 11+) — no extra HTTP dependency needed.
 */
public class GeminiClient {

    private static final String GEMINI_BASE_URL =
            "https://generativelanguage.googleapis.com/v1beta/models/%s:generateContent";

    private final String apiKey;
    private final String model;
    private final HttpClient httpClient;
    private final ObjectMapper objectMapper;

    public GeminiClient(String apiKey, String model) {
        this.apiKey = apiKey;
        this.model = model;
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(30))
                .build();
        this.objectMapper = new ObjectMapper();
    }

    public String generateTestCases(String specContent) throws Exception {
        String requestJson = buildRequestBody(specContent);
        String url = String.format(GEMINI_BASE_URL, model) + "?key=" + apiKey;

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .header("Content-Type", "application/json")
                .timeout(Duration.ofSeconds(120))
                .POST(HttpRequest.BodyPublishers.ofString(requestJson))
                .build();

        System.out.println("Calling Gemini API (model: " + model + ")...");
        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());

        if (response.statusCode() != 200) {
            throw new RuntimeException("Gemini API error [" + response.statusCode() + "]: " + response.body());
        }

        return extractTextFromResponse(response.body());
    }

    private String buildRequestBody(String specContent) throws Exception {
        ObjectNode root = objectMapper.createObjectNode();

        // contents array
        ArrayNode contents = root.putArray("contents");
        ObjectNode content = contents.addObject();
        ArrayNode parts = content.putArray("parts");
        parts.addObject().put("text", buildPrompt(specContent));

        // generation config — low temperature for deterministic code output
        ObjectNode genConfig = root.putObject("generationConfig");
        genConfig.put("temperature", 0.2);
        genConfig.put("maxOutputTokens", 8192);

        return objectMapper.writeValueAsString(root);
    }

    private String extractTextFromResponse(String responseBody) throws Exception {
        JsonNode root = objectMapper.readTree(responseBody);
        JsonNode text = root.path("candidates").get(0)
                .path("content").path("parts").get(0)
                .path("text");

        if (text.isMissingNode()) {
            throw new RuntimeException("Unexpected Gemini response structure: " + responseBody);
        }
        return text.asText();
    }

    private String buildPrompt(String specContent) {
        return """
                You are a senior QA automation engineer expert in REST Assured and JUnit 5.

                Given the OpenAPI specification below, generate a complete Java test class using REST Assured.

                Requirements:
                - Use REST Assured with JUnit 5 (@Test annotations)
                - Cover every endpoint in the spec
                - For each endpoint include:
                    * Happy path test (valid inputs, assert status code + key response fields)
                    * At least one negative test (invalid/missing input, wrong ID, etc.)
                - Use a BASE_URI constant for the server URL
                - Add meaningful test method names (e.g., getUserById_shouldReturn200_whenValidId)
                - Include all required imports
                - Output ONLY the Java class code — no explanations, no markdown fences

                OpenAPI Specification:
                """ + specContent;
    }
}
