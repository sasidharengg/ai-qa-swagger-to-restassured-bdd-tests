package com.practice.instructions;

import com.practice.config.AgentConfig;
import com.practice.model.SpecSummary;

public class TDDTestInstruction {

    public static String build(SpecSummary spec, AgentConfig config) {
        return "You are a senior QA automation engineer expert in REST Assured and TestNG.\n\n"
            + "Generate a complete TestNG test class using REST Assured for the API described below.\n\n"
            + "Requirements:\n"
            + "- Use TestNG annotations: @Test, @BeforeClass, @AfterClass\n"
            + "- Cover EVERY endpoint and HTTP method in the spec\n"
            + "- For each endpoint include:\n"
            + "    * Happy-path test (valid inputs, assert status code + key response fields)\n"
            + "    * At least one negative test (invalid/missing input, wrong ID, etc.)\n"
            + "- Name test methods: <operationId>_shouldReturn<code>_when<condition>\n"
            + "  e.g., getUserById_shouldReturn200_whenValidId\n"
            + "- Use a BASE_URI constant: private static final String BASE_URI = \"" + spec.baseUrl() + "\";\n"
            + "- Use @BeforeClass to configure RestAssured.baseURI\n"
            + "- Include all required import statements\n"
            + "- Use the package: " + config.tddBasePackage + ".tests\n"
            + "- Output ONLY the Java class — no markdown fences, no explanations\n\n"
            + "OpenAPI Specification:\n"
            + spec.rawContent();
    }
}
