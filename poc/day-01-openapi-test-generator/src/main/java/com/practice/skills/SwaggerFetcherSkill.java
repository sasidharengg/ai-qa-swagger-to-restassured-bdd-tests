package com.practice.skills;

import com.practice.config.AgentConfig;

import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;

/**
 * Fetches an OpenAPI/Swagger spec from a URL or reads it from a local file.
 * Returns raw YAML or JSON as a String — no parsing.
 */
public class SwaggerFetcherSkill {

    private final AgentConfig config;
    private final HttpClient httpClient;

    public SwaggerFetcherSkill(AgentConfig config) {
        this.config = config;
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(30))
                .build();
    }

    /** Delegates to fetchFromUrl or readFromFile based on config. */
    public String fetch() throws Exception {
        if (config.useUrl()) {
            return fetchFromUrl(config.swaggerUrl);
        }
        return readFromFile(config.swaggerFilePath);
    }

    public String fetchFromUrl(String url) throws Exception {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .timeout(Duration.ofSeconds(60))
                .GET()
                .build();

        HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
        if (response.statusCode() != 200) {
            throw new RuntimeException("Failed to fetch spec [HTTP " + response.statusCode() + "] from: " + url);
        }
        String body = response.body();
        if (config.agentVerbose) {
            System.out.println("  Fetched " + body.length() + " chars from URL.");
        }
        return body;
    }

    public String readFromFile(String filePath) throws IOException {
        Path path = Path.of(filePath);
        if (!Files.exists(path)) {
            throw new IOException("Spec file not found: " + filePath);
        }
        String content = Files.readString(path, StandardCharsets.UTF_8);
        if (config.agentVerbose) {
            System.out.println("  Read " + content.length() + " chars from file.");
        }
        return content;
    }
}
