package com.practice.agents;

import com.practice.config.AgentConfig;
import com.practice.skills.SwaggerFetcherSkill;

/**
 * Agent responsible for fetching the raw OpenAPI spec content.
 * Delegates to SwaggerFetcherSkill (URL or file).
 */
public class SpecFetcherAgent {

    private final AgentConfig config;
    private final SwaggerFetcherSkill fetcher;

    public SpecFetcherAgent(AgentConfig config) {
        this.config = config;
        this.fetcher = new SwaggerFetcherSkill(config);
    }

    public String run() throws Exception {
        String source = config.useUrl() ? "URL: " + config.swaggerUrl : "file: " + config.swaggerFilePath;
        log("Fetching spec from " + source);
        long start = System.currentTimeMillis();

        String content = fetcher.fetch();

        log("Done. (" + content.length() + " chars) in " + (System.currentTimeMillis() - start) + "ms");
        return content;
    }

    private void log(String msg) {
        System.out.println("[SPEC FETCHER]   " + msg);
    }
}
