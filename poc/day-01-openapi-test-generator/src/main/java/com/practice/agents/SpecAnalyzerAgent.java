package com.practice.agents;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.practice.config.AgentConfig;
import com.practice.model.SpecSummary;
import org.yaml.snakeyaml.Yaml;

import java.util.List;
import java.util.Map;

/**
 * Parses the raw OpenAPI spec (no LLM call) and returns a SpecSummary.
 * Supports both YAML and JSON formats.
 */
public class SpecAnalyzerAgent {

    private final AgentConfig config;
    private final ObjectMapper objectMapper = new ObjectMapper();

    public SpecAnalyzerAgent(AgentConfig config) {
        this.config = config;
    }

    public SpecSummary run(String rawContent) {
        log("Analyzing spec...");

        String title = "UnknownApi";
        String version = "1.0.0";
        String baseUrl = "";
        int endpointCount = 0;

        try {
            Map<String, Object> spec = rawContent.trim().startsWith("{")
                    ? parseJson(rawContent)
                    : parseYaml(rawContent);

            title         = safeGet(spec, "info", "title");
            version       = safeGet(spec, "info", "version");
            baseUrl       = resolveBaseUrl(spec);
            endpointCount = countEndpoints(spec);

        } catch (Exception e) {
            log("Warning: could not fully parse spec metadata — using defaults. (" + e.getMessage() + ")");
        }

        log("Title: " + title + " v" + version + " | " + endpointCount + " path(s) | Base: " + baseUrl);
        return new SpecSummary(title, version, baseUrl, rawContent, endpointCount);
    }

    @SuppressWarnings("unchecked")
    private Map<String, Object> parseYaml(String content) {
        return (Map<String, Object>) new Yaml().load(content);
    }

    @SuppressWarnings("unchecked")
    private Map<String, Object> parseJson(String content) throws Exception {
        JsonNode root = objectMapper.readTree(content);
        return objectMapper.convertValue(root, Map.class);
    }

    @SuppressWarnings("unchecked")
    private String safeGet(Map<String, Object> map, String... keys) {
        Object current = map;
        for (String key : keys) {
            if (!(current instanceof Map)) return "";
            current = ((Map<String, Object>) current).get(key);
        }
        return current != null ? current.toString() : "";
    }

    @SuppressWarnings("unchecked")
    private String resolveBaseUrl(Map<String, Object> spec) {
        // OpenAPI 3.x — servers array
        Object servers = spec.get("servers");
        if (servers instanceof List) {
            List<?> list = (List<?>) servers;
            if (!list.isEmpty() && list.get(0) instanceof Map) {
                Map<?, ?> first = (Map<?, ?>) list.get(0);
                Object url = first.get("url");
                if (url != null) return url.toString();
            }
        }
        // Swagger 2.x — host + basePath
        Object host = spec.get("host");
        Object basePath = spec.get("basePath");
        if (host != null) {
            return "https://" + host + (basePath != null ? basePath : "");
        }
        return "";
    }

    @SuppressWarnings("unchecked")
    private int countEndpoints(Map<String, Object> spec) {
        Object paths = spec.get("paths");
        if (paths instanceof Map) return ((Map<?, ?>) paths).size();
        return 0;
    }

    private void log(String msg) {
        System.out.println("[SPEC ANALYZER]  " + msg);
    }
}
