package com.practice.model;

/**
 * Immutable summary of a parsed OpenAPI spec.
 * Produced by SpecAnalyzerAgent and passed to all generator agents.
 */
public final class SpecSummary {

    private final String title;
    private final String version;
    private final String baseUrl;
    private final String rawContent;
    private final int endpointCount;

    public SpecSummary(String title, String version, String baseUrl, String rawContent, int endpointCount) {
        this.title = title;
        this.version = version;
        this.baseUrl = baseUrl;
        this.rawContent = rawContent;
        this.endpointCount = endpointCount;
    }

    public String title()         { return title; }
    public String version()       { return version; }
    public String baseUrl()       { return baseUrl; }
    public String rawContent()    { return rawContent; }
    public int endpointCount()    { return endpointCount; }

    /**
     * Sanitized title for use as a Java class name prefix.
     * e.g. "User Management API" → "UserManagementApi"
     */
    public String classNamePrefix() {
        if (title == null || title.isBlank()) return "Api";
        String[] words = title.trim().split("[\\s\\-_/]+");
        StringBuilder sb = new StringBuilder();
        for (String word : words) {
            if (!word.isEmpty()) {
                sb.append(Character.toUpperCase(word.charAt(0)));
                if (word.length() > 1) sb.append(word.substring(1).toLowerCase());
            }
        }
        return sb.toString().replaceAll("[^A-Za-z0-9]", "");
    }
}
