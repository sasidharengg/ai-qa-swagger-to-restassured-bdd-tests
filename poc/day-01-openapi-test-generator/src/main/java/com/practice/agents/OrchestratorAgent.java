package com.practice.agents;

import com.practice.config.AgentConfig;
import com.practice.model.GeneratedFile;
import com.practice.model.SpecSummary;
import com.practice.skills.GeminiClientSkill;

import java.util.List;

/**
 * Top-level coordinator. Runs the full pipeline:
 *   SpecFetcher → SpecAnalyzer → BDD/TDD Generator → FileWriter
 */
public class OrchestratorAgent {

    private final AgentConfig config;

    public OrchestratorAgent(AgentConfig config) {
        this.config = config;
    }

    public void run() throws Exception {
        long pipelineStart = System.currentTimeMillis();

        printBanner();
        log("Starting pipeline  [style=" + config.testStyle.toUpperCase()
                + "  model=" + config.geminiModel + "]");

        // 1. Fetch spec
        SpecFetcherAgent fetcher = new SpecFetcherAgent(config);
        String rawContent = fetcher.run();

        // 2. Analyze spec
        SpecAnalyzerAgent analyzer = new SpecAnalyzerAgent(config);
        SpecSummary spec = analyzer.run(rawContent);

        // 3. Generate
        GeminiClientSkill gemini = new GeminiClientSkill(config);
        List<GeneratedFile> files;

        if (config.isBdd()) {
            log("Running BDD generation pipeline (" + config.bddRunnerType + " runner)...");
            files = new BDDGeneratorAgent(config, gemini).run(spec);
        } else {
            log("Running TDD generation pipeline (TestNG)...");
            files = new TDDGeneratorAgent(config, gemini).run(spec);
        }

        // 4. Write files
        new FileWriterAgent(config).run(files);

        long total = System.currentTimeMillis() - pipelineStart;
        log("DONE in " + total + "ms  —  " + files.size() + " files generated.");
        System.out.println();
        System.out.println("  Next step: copy the files from " + config.outputBaseDir
                + "/ into your test project and add the required dependencies.");
        System.out.println("  See docs/ARCHITECTURE.md for dependency reference.");
        System.out.println();
    }

    private void printBanner() {
        System.out.println();
        System.out.println("╔═══════════════════════════════════════════════════════╗");
        System.out.println("║    AI QA Test Generator  —  Multi-Agent Edition       ║");
        System.out.println("╚═══════════════════════════════════════════════════════╝");
        System.out.println();
    }

    private void log(String msg) {
        System.out.println("[ORCHESTRATOR]   " + msg);
    }
}
