package com.practice.config;

import java.util.Properties;

/**
 * Typed configuration loaded from config.properties.
 * All fields are final — load once at startup, pass around immutably.
 */
public class AgentConfig {

    // Gemini
    public final String geminiApiKey;
    public final String geminiModel;

    // Input
    public final String swaggerUrl;
    public final String swaggerFilePath;

    // Style
    public final String testStyle;   // "bdd" or "tdd"

    // BDD options
    public final String bddRunnerType;       // "junit5" or "junit4"
    public final boolean bddGeneratePojos;
    public final boolean bddGenerateRunner;
    public final String bddBasePackage;

    // TDD options
    public final boolean tddGeneratePojos;
    public final boolean tddGenerateHelpers;
    public final String tddBasePackage;

    // Output
    public final String outputBaseDir;

    // Agent behaviour
    public final boolean agentVerbose;
    public final int agentMaxRetries;

    public AgentConfig(Properties p) {
        geminiApiKey      = p.getProperty("gemini.api.key", "");
        geminiModel       = p.getProperty("gemini.model", "gemini-1.5-pro");

        swaggerUrl        = p.getProperty("swagger.url", "").trim();
        swaggerFilePath   = p.getProperty("swagger.file.path", "specs/sample-api.yaml").trim();

        testStyle         = p.getProperty("test.style", "bdd").trim().toLowerCase();

        bddRunnerType     = p.getProperty("bdd.runner.type", "junit5").trim().toLowerCase();
        bddGeneratePojos  = Boolean.parseBoolean(p.getProperty("bdd.generate.pojos", "true"));
        bddGenerateRunner = Boolean.parseBoolean(p.getProperty("bdd.generate.runner", "true"));
        bddBasePackage    = p.getProperty("bdd.base.package", "com.generated.tests").trim();

        tddGeneratePojos    = Boolean.parseBoolean(p.getProperty("tdd.generate.pojos", "true"));
        tddGenerateHelpers  = Boolean.parseBoolean(p.getProperty("tdd.generate.helpers", "true"));
        tddBasePackage      = p.getProperty("tdd.base.package", "com.generated.tests").trim();

        outputBaseDir     = p.getProperty("output.base.dir", "generated-tests").trim();

        agentVerbose      = Boolean.parseBoolean(p.getProperty("agent.verbose", "true"));
        agentMaxRetries   = Integer.parseInt(p.getProperty("agent.max.retries", "2"));
    }

    public boolean isBdd()   { return "bdd".equals(testStyle); }
    public boolean isTdd()   { return "tdd".equals(testStyle); }
    public boolean useUrl()  { return swaggerUrl != null && !swaggerUrl.isBlank(); }
}
