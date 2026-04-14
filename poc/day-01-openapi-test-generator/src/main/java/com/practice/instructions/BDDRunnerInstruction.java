package com.practice.instructions;

import com.practice.config.AgentConfig;

public class BDDRunnerInstruction {

    public static String build(AgentConfig config) {
        String runnerStyle = "junit5".equals(config.bddRunnerType)
                ? "JUnit 5 using @Suite and @SelectClasspathResource annotations (cucumber-junit-platform-engine)"
                : "JUnit 4 using @RunWith(Cucumber.class) and @CucumberOptions";

        return "You are an expert Java automation engineer.\n\n"
            + "Generate a Cucumber runner class using " + runnerStyle + ".\n\n"
            + "Requirements:\n"
            + "- Package: " + config.bddBasePackage + ".runner\n"
            + "- Features path: \"classpath:features\"\n"
            + "- Glue (step definitions): " + config.bddBasePackage + ".stepdefs\n"
            + "- Class name: CucumberRunner\n"
            + "- Include plugin options for pretty console output and HTML report\n"
            + "- Output ONLY the Java class — no markdown fences, no explanations\n";
    }
}
