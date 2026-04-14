package com.practice.rules;

import com.practice.config.AgentConfig;

import java.util.ArrayList;
import java.util.List;

/**
 * Determines which artifacts to generate based on config.
 * Returns ordered lists — order matters for dependency chains.
 */
public class GenerationRules {

    /**
     * Returns the ordered list of BDD artifacts to generate.
     * "feature" and "stepdefs" are always first (stepdefs depend on feature).
     */
    public static List<String> getBDDArtifacts(AgentConfig config) {
        List<String> artifacts = new ArrayList<>();
        artifacts.add("feature");    // always
        artifacts.add("stepdefs");   // always, depends on feature
        if (config.bddGeneratePojos)  artifacts.add("pojos");
        if (config.bddGenerateRunner) artifacts.add("runner");
        return artifacts;
    }

    /**
     * Returns the ordered list of TDD artifacts to generate.
     * "tests" is always first.
     */
    public static List<String> getTDDArtifacts(AgentConfig config) {
        List<String> artifacts = new ArrayList<>();
        artifacts.add("tests");    // always
        if (config.tddGeneratePojos)   artifacts.add("pojos");
        if (config.tddGenerateHelpers) artifacts.add("helpers");
        return artifacts;
    }
}
