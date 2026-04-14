package com.practice.agents;

import com.practice.config.AgentConfig;
import com.practice.instructions.BDDPojoInstruction;
import com.practice.instructions.TDDHelperInstruction;
import com.practice.instructions.TDDTestInstruction;
import com.practice.model.GeneratedFile;
import com.practice.model.SpecSummary;
import com.practice.rules.GenerationRules;
import com.practice.skills.GeminiClientSkill;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Generates TDD test artifacts (TestNG + REST Assured) via sequential Gemini calls.
 *
 * Sequence:
 *   1. TestNG test class  — always
 *   2. POJOs              — if tdd.generate.pojos=true (reuses BDDPojoInstruction)
 *   3. Helper class       — if tdd.generate.helpers=true
 */
public class TDDGeneratorAgent {

    private final AgentConfig config;
    private final GeminiClientSkill gemini;
    private final List<String> artifacts;

    public TDDGeneratorAgent(AgentConfig config, GeminiClientSkill gemini) {
        this.config = config;
        this.gemini = gemini;
        this.artifacts = GenerationRules.getTDDArtifacts(config);
    }

    public List<GeneratedFile> run(SpecSummary spec) throws Exception {
        List<GeneratedFile> files = new ArrayList<>();
        String prefix = spec.classNamePrefix();
        int total = artifacts.size();
        int step = 0;

        for (String artifact : artifacts) {
            step++;

            if ("tests".equals(artifact)) {
                log(step, total, "Generating TestNG test class...");
                long t = now();
                String testContent = gemini.generateWithRetry(TDDTestInstruction.build(spec, config));
                files.add(new GeneratedFile("tdd/tests/" + prefix + "Test.java", testContent));
                log(step, total, "Test class ready. (" + testContent.length() + " chars) in " + elapsed(t) + "ms");

            } else if ("pojos".equals(artifact)) {
                log(step, total, "Generating POJOs...");
                long t = now();
                String pojoContent = gemini.generateWithRetry(
                        BDDPojoInstruction.build(spec, config.tddBasePackage));
                List<GeneratedFile> pojos = splitPojoFiles(pojoContent, "tdd/pojos/");
                files.addAll(pojos);
                log(step, total, "POJOs ready. (" + pojos.size() + " class(es)) in " + elapsed(t) + "ms");

            } else if ("helpers".equals(artifact)) {
                log(step, total, "Generating REST Assured helper class...");
                long t = now();
                String helperContent = gemini.generateWithRetry(TDDHelperInstruction.build(spec, config));
                files.add(new GeneratedFile("tdd/helpers/" + prefix + "Helper.java", helperContent));
                log(step, total, "Helper ready. in " + elapsed(t) + "ms");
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
        System.out.println("[TDD GENERATOR]  [" + step + "/" + total + "] " + msg);
    }

    private long now()           { return System.currentTimeMillis(); }
    private long elapsed(long t) { return System.currentTimeMillis() - t; }
}
