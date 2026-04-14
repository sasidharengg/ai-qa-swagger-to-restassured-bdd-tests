package com.practice.instructions;

import com.practice.config.AgentConfig;
import com.practice.model.SpecSummary;

public class BDDPojoInstruction {

    public static String build(SpecSummary spec, String basePackage) {
        return "You are an expert Java engineer.\n\n"
            + "Generate Java POJO classes for every schema defined in the components/schemas section of the OpenAPI specification below.\n\n"
            + "Requirements:\n"
            + "- One class per schema object\n"
            + "- Use Jackson annotations: @JsonProperty on each field\n"
            + "- Include a no-args constructor and a fully-parameterised constructor\n"
            + "- Include getters and setters\n"
            + "- Use the package: " + basePackage + ".pojos\n"
            + "- For each class, prefix its content with exactly this delimiter line (replace ClassName with the actual class name):\n"
            + "  --- FILE: ClassName.java ---\n"
            + "- Output ONLY valid Java code — no markdown fences, no explanations\n\n"
            + "OpenAPI Specification:\n"
            + spec.rawContent();
    }

    public static String build(SpecSummary spec, AgentConfig config) {
        return build(spec, config.bddBasePackage);
    }
}
