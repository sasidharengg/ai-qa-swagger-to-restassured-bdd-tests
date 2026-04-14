package com.practice.agents;

import com.practice.config.AgentConfig;
import com.practice.instructions.BDDFeatureInstruction;
import com.practice.instructions.BDDPojoInstruction;
import com.practice.instructions.BDDRunnerInstruction;
import com.practice.instructions.BDDStepDefInstruction;
import com.practice.model.GeneratedFile;
import com.practice.model.SpecSummary;
import com.practice.rules.GenerationRules;
import com.practice.skills.GeminiClientSkill;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Generates BDD test artifacts via sequential Gemini calls.
 *
 * Dependency chain (order matters):
 *   1. Feature file  — no dependency
 *   2. Step defs     — depends on feature content (ensures @Given/@When/@Then match exactly)
 *   3. POJOs         — independent
 *   4. Runner        — independent
 */
public class BDDGeneratorAgent {

    private final AgentConfig config;
    private final GeminiClientSkill gemini;
    private final List<String> artifacts;

    public BDDGeneratorAgent(AgentConfig config, GeminiClientSkill gemini) {
        this.config = config;
        this.gemini = gemini;
        this.artifacts = GenerationRules.getBDDArtifacts(config);
    }

    public List<GeneratedFile> run(SpecSummary spec) throws Exception {
        List<GeneratedFile> files = new ArrayList<>();
        String prefix = spec.classNamePrefix();
        int total = artifacts.size();
        int step = 0;
        String featureContent = null;

        for (String artifact : artifacts) {
            step++;

            if ("feature".equals(artifact)) {
                log(step, total, "Generating Gherkin feature file...");
                long t = now();
                featureContent = gemini.generateWithRetry(BDDFeatureInstruction.build(spec, config));
                files.add(new GeneratedFile("bdd/features/" + prefix + ".feature", featureContent));
                log(step, total, "Feature file ready. (" + featureContent.length() + " chars) in " + elapsed(t) + "ms");

            } else if ("stepdefs".equals(artifact)) {
                log(step, total, "Generating step definitions (using feature as context)...");
                long t = now();
                String stepContent = gemini.generateWithRetry(
                        BDDStepDefInstruction.build(spec, featureContent, config));
                files.add(new GeneratedFile("bdd/stepdefs/" + prefix + "Steps.java", stepContent));
                log(step, total, "Step definitions ready. (" + stepContent.length() + " chars) in " + elapsed(t) + "ms");

            } else if ("pojos".equals(artifact)) {
                log(step, total, "Generating POJOs...");
                long t = now();
                String pojoContent = gemini.generateWithRetry(BDDPojoInstruction.build(spec, config));
                List<GeneratedFile> pojos = splitPojoFiles(pojoContent, "bdd/pojos/");
                files.addAll(pojos);
                log(step, total, "POJOs ready. (" + pojos.size() + " class(es)) in " + elapsed(t) + "ms");

            } else if ("runner".equals(artifact)) {
                log(step, total, "Generating Cucumber runner class...");
                long t = now();
                String runnerContent = gemini.generateWithRetry(BDDRunnerInstruction.build(config));
                files.add(new GeneratedFile("bdd/runner/CucumberRunner.java", runnerContent));
                log(step, total, "Runner ready. in " + elapsed(t) + "ms");
            }
        }

        return files;
    }

    private List<GeneratedFile> splitPojoFiles(String content, String prefix) {
        List<GeneratedFile> result = new ArrayList<>();
        Pattern namePattern = Pattern.compile("(?m)^--- FILE: (.+?\\.java) ---");
        Matcher matcher = namePattern.matcher(content);

        List<String> names = new ArrayList<>();
        while (matcher.find()) names.add(matcher.group(1));

        String[] parts = content.split("(?m)^--- FILE: .+?\\.java ---\\s*\\n?");

        if (names.isEmpty() || parts.length <= 1) {
            result.add(new GeneratedFile(prefix + "Models.java", content.trim()));
            return result;
        }

        for (int i = 0; i < names.size(); i++) {
            String body = (i + 1 < parts.length) ? parts[i + 1].trim() : "";
            if (!body.isEmpty()) {
                result.add(new GeneratedFile(prefix + names.get(i), body));
            }
        }
        return result;
    }

    private void log(int step, int total, String msg) {
        System.out.println("[BDD GENERATOR]  [" + step + "/" + total + "] " + msg);
    }

    private long now()           { return System.currentTimeMillis(); }
    private long elapsed(long t) { return System.currentTimeMillis() - t; }
}
